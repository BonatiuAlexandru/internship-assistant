package ro.bonatiu.internship.dto;

import jakarta.validation.constraints.NotNull;
import ro.bonatiu.internship.entity.InterviewType;

import java.time.LocalDateTime;

public record InterviewRequest(
        @NotNull(message = "Data interviului este obligatorie")
        LocalDateTime scheduledAt,
        InterviewType type,
        String notes,
        String result
) {
}
