package ro.bonatiu.internship.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UserSkillRequest(
        @NotNull(message = "skillId este obligatoriu")
        Long skillId,
        @Min(value = 1, message = "Nivelul minim e 1")
        @Max(value = 5, message = "Nivelul maxim e 5")
        int level
) {
}
