package ro.bonatiu.internship.dto;

import ro.bonatiu.internship.entity.Interview;
import ro.bonatiu.internship.entity.InterviewType;

import java.time.LocalDateTime;

public record InterviewResponse(Long id, Long applicationId, LocalDateTime scheduledAt,
                                InterviewType type, String notes, String result) {
    public static InterviewResponse from(Interview i) {
        return new InterviewResponse(i.getId(), i.getApplication().getId(), i.getScheduledAt(),
                i.getType(), i.getNotes(), i.getResult());
    }
}
