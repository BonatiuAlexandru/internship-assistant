package ro.bonatiu.internship.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ro.bonatiu.internship.entity.JobSource;
import ro.bonatiu.internship.entity.Skill;
import ro.bonatiu.internship.entity.SkillCategory;
import ro.bonatiu.internship.entity.SourceType;
import ro.bonatiu.internship.repository.JobSourceRepository;
import ro.bonatiu.internship.repository.SkillRepository;

import java.util.Map;

// Rulează o dată la pornirea serverului și pune în baza de date datele de bază
// (sursele de joburi și competențele uzuale), doar dacă lipsesc.
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final JobSourceRepository jobSourceRepository;
    private final SkillRepository skillRepository;

    @Override
    public void run(String... args) {
        addSource("Manual", SourceType.MANUAL, null);
        addSource("Remotive", SourceType.API, "https://remotive.com/api/remote-jobs");

        Map<String, SkillCategory> skills = Map.ofEntries(
                Map.entry("Java", SkillCategory.LANGUAGE),
                Map.entry("Python", SkillCategory.LANGUAGE),
                Map.entry("JavaScript", SkillCategory.LANGUAGE),
                Map.entry("TypeScript", SkillCategory.LANGUAGE),
                Map.entry("C#", SkillCategory.LANGUAGE),
                Map.entry("SQL", SkillCategory.DATABASE),
                Map.entry("PostgreSQL", SkillCategory.DATABASE),
                Map.entry("MongoDB", SkillCategory.DATABASE),
                Map.entry("Spring Boot", SkillCategory.FRAMEWORK),
                Map.entry("React", SkillCategory.FRAMEWORK),
                Map.entry("Git", SkillCategory.TOOL),
                Map.entry("Docker", SkillCategory.TOOL),
                Map.entry("English", SkillCategory.SOFT_SKILL)
        );
        skills.forEach((name, category) -> {
            if (skillRepository.findByNameIgnoreCase(name).isEmpty()) {
                Skill skill = new Skill();
                skill.setName(name);
                skill.setCategory(category);
                skillRepository.save(skill);
            }
        });
    }

    private void addSource(String name, SourceType type, String url) {
        if (jobSourceRepository.findByName(name).isEmpty()) {
            JobSource source = new JobSource();
            source.setName(name);
            source.setType(type);
            source.setApiUrl(url);
            jobSourceRepository.save(source);
        }
    }
}
