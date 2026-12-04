package ro.bonatiu.internship.dto;

import jakarta.validation.constraints.NotBlank;
import ro.bonatiu.internship.entity.SkillCategory;

public record SkillRequest(
        @NotBlank(message = "Numele competenței este obligatoriu")
        String name,
        SkillCategory category
) {
}
