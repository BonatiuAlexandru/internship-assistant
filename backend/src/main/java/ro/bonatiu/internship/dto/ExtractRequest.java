package ro.bonatiu.internship.dto;

import jakarta.validation.constraints.NotBlank;

public record ExtractRequest(
        @NotBlank(message = "Lipește textul anunțului")
        String text
) {
}
