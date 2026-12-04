package ro.bonatiu.internship.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import ro.bonatiu.internship.entity.JobLevel;

import java.time.LocalDate;
import java.util.List;

public record JobRequest(
        @NotBlank(message = "Titlul este obligatoriu")
        String title,
        @NotNull(message = "companyId este obligatoriu")
        Long companyId,
        String url,
        String location,
        boolean remote,
        JobLevel level,
        String description,
        LocalDate deadline,
        List<Long> skillIds // competențele cerute
) {
}
