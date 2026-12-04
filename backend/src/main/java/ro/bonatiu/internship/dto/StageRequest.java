package ro.bonatiu.internship.dto;

import jakarta.validation.constraints.NotNull;
import ro.bonatiu.internship.entity.ApplicationStage;

public record StageRequest(
        @NotNull(message = "stage este obligatoriu")
        ApplicationStage stage
) {
}
