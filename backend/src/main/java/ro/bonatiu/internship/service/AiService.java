package ro.bonatiu.internship.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.bonatiu.internship.ai.AiClient;
import ro.bonatiu.internship.dto.JobRequest;
import ro.bonatiu.internship.dto.JobResponse;
import ro.bonatiu.internship.entity.*;
import ro.bonatiu.internship.repository.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiService {

    private final AiClient aiClient;
    private final ObjectMapper objectMapper;
    private final ApplicationService applicationService;
    private final ApplicationRepository applicationRepository;
    private final UserSkillRepository userSkillRepository;
    private final JobSkillRepository jobSkillRepository;
    private final PrepQuestionRepository prepQuestionRepository;
    private final SkillRepository skillRepository;
    private final CompanyRepository companyRepository;
    private final JobService jobService;

    // AI #1: cât de potrivit e utilizatorul pentru job + ce îi lipsește
    public Application analyzeMatch(Long applicationId) {
        Application application = applicationService.findById(applicationId);
        Job job = application.getJob();

        String system = """
                Ești un consilier de carieră pentru studenți în IT. Răspunde DOAR cu JSON, în limba română,
                cu forma: {"score": <număr 0-100>, "strengths": "<ce se potrivește>",
                "missing": "<ce îi lipsește>", "advice": "<ce să învețe, concret, în 1-2 propoziții>"}
                """;
        String user = "Competențele studentului: " + userSkills(application.getUser().getId())
                + "\nJobul: " + job.getTitle() + " la " + job.getCompany().getName()
                + "\nCompetențe cerute: " + jobSkills(job.getId())
                + "\nDescriere: " + nullToEmpty(job.getDescription());

        JsonNode json = parse(aiClient.askForJson(system, user));
        application.setMatchScore(Math.max(0, Math.min(100, json.path("score").asInt(0))));
        application.setAiAnalysis("Puncte forte: " + json.path("strengths").asText("")
                + "\nÎți lipsește: " + json.path("missing").asText("")
                + "\nSfat: " + json.path("advice").asText(""));
        return applicationRepository.save(application);
    }

    // AI #2: întrebări probabile la interviu pentru jobul respectiv (se salvează în prep_questions)
    @Transactional
    public List<PrepQuestion> generatePrepQuestions(Long applicationId) {
        Application application = applicationService.findById(applicationId);
        Job job = application.getJob();

        String system = """
                Ești un intervievator tehnic. Generează 5 întrebări probabile la interviu pentru jobul dat,
                potrivite pentru un student/junior. Răspunde DOAR cu JSON, în limba română, cu forma:
                {"questions": [{"question": "...", "tip": "<cum să răspundă, pe scurt>", "topic": "<ex: Java, SQL, HR>"}]}
                """;
        String user = "Jobul: " + job.getTitle() + " la " + job.getCompany().getName()
                + "\nCompetențe cerute: " + jobSkills(job.getId())
                + "\nDescriere: " + nullToEmpty(job.getDescription());

        JsonNode json = parse(aiClient.askForJson(system, user));
        prepQuestionRepository.deleteByApplicationId(applicationId); // înlocuim setul vechi
        List<PrepQuestion> saved = new ArrayList<>();
        for (JsonNode q : json.path("questions")) {
            PrepQuestion pq = new PrepQuestion();
            pq.setApplication(application);
            pq.setQuestion(q.path("question").asText(""));
            pq.setTip(q.path("tip").asText(""));
            pq.setTopic(q.path("topic").asText(""));
            if (!pq.getQuestion().isBlank()) {
                saved.add(prepQuestionRepository.save(pq));
            }
        }
        return saved;
    }

    public List<PrepQuestion> getPrepQuestions(Long applicationId) {
        applicationService.findById(applicationId);
        return prepQuestionRepository.findByApplicationId(applicationId);
    }

    // AI #3: lipești textul unui anunț (de pe LinkedIn, eJobs...) și AI-ul extrage datele; jobul se creează
    public JobResponse extractAndCreateJob(String adText) {
        String knownSkills = skillRepository.findAll().stream().map(Skill::getName).collect(Collectors.joining(", "));
        String system = """
                Extragi date dintr-un anunț de job. Răspunde DOAR cu JSON, cu forma:
                {"title": "...", "company": "...", "location": "...", "remote": true/false,
                 "level": "INTERNSHIP|JUNIOR|MID|SENIOR|UNKNOWN", "description": "<rezumat în 2-3 propoziții>",
                 "skills": ["..."]}
                La "skills" folosește DOAR nume din această listă: %s
                """.formatted(knownSkills);

        JsonNode json = parse(aiClient.askForJson(system, adText));

        String companyName = json.path("company").asText("Necunoscut");
        Company company = companyRepository.findByName(companyName).orElseGet(() -> {
            Company c = new Company();
            c.setName(companyName);
            return companyRepository.save(c);
        });

        List<Long> skillIds = new ArrayList<>();
        for (JsonNode s : json.path("skills")) {
            skillRepository.findByNameIgnoreCase(s.asText()).ifPresent(skill -> skillIds.add(skill.getId()));
        }

        JobLevel level;
        try {
            level = JobLevel.valueOf(json.path("level").asText("UNKNOWN"));
        } catch (IllegalArgumentException e) {
            level = JobLevel.UNKNOWN;
        }

        JobRequest request = new JobRequest(
                json.path("title").asText("Job fără titlu"),
                company.getId(),
                null,
                json.path("location").asText(null),
                json.path("remote").asBoolean(false),
                level,
                json.path("description").asText(null),
                null,
                skillIds
        );
        return jobService.create(request);
    }

    private String userSkills(Long userId) {
        List<UserSkill> skills = userSkillRepository.findByUserId(userId);
        if (skills.isEmpty()) return "(nicio competență adăugată)";
        return skills.stream()
                .map(us -> us.getSkill().getName() + " (nivel " + us.getLevel() + "/5)")
                .collect(Collectors.joining(", "));
    }

    private String jobSkills(Long jobId) {
        return jobSkillRepository.findByJobId(jobId).stream()
                .map(js -> js.getSkill().getName())
                .collect(Collectors.joining(", "));
    }

    private JsonNode parse(String text) {
        try {
            return objectMapper.readTree(text);
        } catch (Exception e) {
            throw new IllegalStateException("AI-ul a răspuns într-un format greșit. Încearcă din nou.");
        }
    }

    private String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
