package ro.bonatiu.internship.dto;

import ro.bonatiu.internship.entity.Notification;

import java.time.LocalDateTime;

public record NotificationResponse(Long id, String message, Long jobId, boolean read, LocalDateTime createdAt) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getMessage(),
                n.getJob() != null ? n.getJob().getId() : null, n.isRead(), n.getCreatedAt());
    }
}
