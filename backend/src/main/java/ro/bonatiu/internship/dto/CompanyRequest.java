package ro.bonatiu.internship.dto;

import jakarta.validation.constraints.NotBlank;

// Ce primește serverul de la client când creează/modifică o companie.
// "record" = clasă scurtă, doar cu date (Java creează singur constructor, getteri, equals).
public record CompanyRequest(
        @NotBlank(message = "Numele companiei este obligatoriu")
        String name,
        String website,
        String careersUrl
) {
}
