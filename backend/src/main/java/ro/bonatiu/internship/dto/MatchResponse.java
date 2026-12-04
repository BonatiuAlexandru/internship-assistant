package ro.bonatiu.internship.dto;

// Un job potrivit pentru utilizator + scorul simplu (procent competențe pe care le are)
public record MatchResponse(
        JobResponse job,
        int requiredSkills,
        int matchedSkills,
        int matchPercent
) {
}
