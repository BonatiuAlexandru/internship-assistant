package ro.bonatiu.internship.dto;

import jakarta.validation.constraints.NotNull;

public record ApplicationRequest(
        @NotNull(message = "jobId este obligatoriu")
        Long jobId,
        String notes
) {
}
