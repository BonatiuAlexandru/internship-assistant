package ro.bonatiu.internship.dto;

import ro.bonatiu.internship.entity.Application;
import ro.bonatiu.internship.entity.ApplicationStage;

import java.time.LocalDateTime;

public record ApplicationResponse(
        Long id,
        Long userId,
        Long jobId,
        String jobTitle,
        String companyName,
        ApplicationStage stage,
        Integer matchScore,
        String aiAnalysis,
        String notes,
        LocalDateTime updatedAt
) {
    public static ApplicationResponse from(Application a) {
        return new ApplicationResponse(a.getId(), a.getUser().getId(), a.getJob().getId(),
                a.getJob().getTitle(), a.getJob().getCompany().getName(), a.getStage(),
                a.getMatchScore(), a.getAiAnalysis(), a.getNotes(), a.getUpdatedAt());
    }
}
