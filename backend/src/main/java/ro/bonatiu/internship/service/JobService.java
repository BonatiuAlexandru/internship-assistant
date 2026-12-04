package ro.bonatiu.internship.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.bonatiu.internship.dto.JobRequest;
import ro.bonatiu.internship.dto.JobResponse;
import ro.bonatiu.internship.entity.Job;
import ro.bonatiu.internship.entity.JobLevel;
import ro.bonatiu.internship.entity.JobSkill;
import ro.bonatiu.internship.entity.JobSource;
import ro.bonatiu.internship.exception.NotFoundException;
import ro.bonatiu.internship.repository.JobRepository;
import ro.bonatiu.internship.repository.JobSkillRepository;
import ro.bonatiu.internship.repository.JobSourceRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;
    private final JobSourceRepository jobSourceRepository;
    private final CompanyService companyService;
    private final SkillService skillService;
    private final NotificationService notificationService;

    public List<JobResponse> findAll() {
        return jobRepository.findAll().stream().map(this::toResponse).toList();
    }

    public JobResponse findById(Long id) {
        return toResponse(getJob(id));
    }

    public Job getJob(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Jobul cu id " + id + " nu există"));
    }

    // Joburile adăugate de mână (din Postman / site) au sursa "Manual"
    @Transactional
    public JobResponse create(JobRequest request) {
        JobSource manual = jobSourceRepository.findByName("Manual")
                .orElseThrow(() -> new IllegalStateException("Sursa Manual lipsește"));
        Job job = new Job();
        job.setSource(manual);
        copyFields(request, job);
        Job saved = jobRepository.save(job);
        saveSkills(saved, request.skillIds());
        notificationService.notifyMatchingUsers(saved); // anunță live utilizatorii potriviți
        return toResponse(saved);
    }

    @Transactional
    public JobResponse update(Long id, JobRequest request) {
        Job job = getJob(id);
        copyFields(request, job);
        jobRepository.save(job);
        if (request.skillIds() != null) {
            jobSkillRepository.deleteByJobId(id);
            jobSkillRepository.flush();
            saveSkills(job, request.skillIds());
        }
        return toResponse(job);
    }

    @Transactional
    public void delete(Long id) {
        Job job = getJob(id);
        jobSkillRepository.deleteByJobId(id);
        jobRepository.delete(job);
    }

    // COMPLEX: închide un job (nu mai acceptă aplicări), fără să-l ștergem
    public JobResponse close(Long id) {
        Job job = getJob(id);
        job.setOpen(false);
        return toResponse(jobRepository.save(job));
    }

    // COMPLEX: căutare cu filtre opționale (oricare poate lipsi)
    public List<JobResponse> search(String q, Boolean remote, JobLevel level, String skill, boolean onlyOpen) {
        return jobRepository.findAll().stream()
                .filter(j -> !onlyOpen || j.isOpen())
                .filter(j -> remote == null || j.isRemote() == remote)
                .filter(j -> level == null || j.getLevel() == level)
                .filter(j -> q == null || q.isBlank()
                        || j.getTitle().toLowerCase().contains(q.toLowerCase())
                        || j.getCompany().getName().toLowerCase().contains(q.toLowerCase()))
                .map(this::toResponse)
                .filter(r -> skill == null || skill.isBlank()
                        || r.skills().stream().anyMatch(s -> s.equalsIgnoreCase(skill)))
                .toList();
    }

    private void copyFields(JobRequest request, Job job) {
        job.setTitle(request.title());
        job.setCompany(companyService.findById(request.companyId()));
        job.setUrl(request.url());
        job.setLocation(request.location());
        job.setRemote(request.remote());
        job.setLevel(request.level() != null ? request.level() : JobLevel.UNKNOWN);
        job.setDescription(request.description());
        job.setDeadline(request.deadline());
    }

    private void saveSkills(Job job, List<Long> skillIds) {
        if (skillIds == null) return;
        for (Long skillId : skillIds) {
            JobSkill jobSkill = new JobSkill();
            jobSkill.setJob(job);
            jobSkill.setSkill(skillService.findById(skillId));
            jobSkillRepository.save(jobSkill);
        }
    }

    public JobResponse toResponse(Job job) {
        List<String> skills = jobSkillRepository.findByJobId(job.getId()).stream()
                .map(js -> js.getSkill().getName())
                .toList();
        return JobResponse.from(job, skills);
    }
}
