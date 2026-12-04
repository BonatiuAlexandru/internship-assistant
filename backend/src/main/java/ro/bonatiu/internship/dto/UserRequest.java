package ro.bonatiu.internship.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "Numele este obligatoriu")
        String name,
        @NotBlank(message = "Emailul este obligatoriu")
        @Email(message = "Email invalid")
        String email,
        @Size(min = 6, message = "Parola trebuie să aibă minim 6 caractere")
        String password, // la update poate lipsi (null) -> parola rămâne aceeași
        String city,
        Boolean acceptsRemote
) {
}
