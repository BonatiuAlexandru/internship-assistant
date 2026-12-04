package ro.bonatiu.internship.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ro.bonatiu.internship.dto.NotificationResponse;
import ro.bonatiu.internship.service.NotificationService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/users/{userId}/notifications")
    public List<NotificationResponse> getForUser(@PathVariable Long userId) {
        return notificationService.findForUser(userId).stream().map(NotificationResponse::from).toList();
    }

    @GetMapping("/users/{userId}/notifications/unread-count")
    public Map<String, Long> unreadCount(@PathVariable Long userId) {
        return Map.of("unread", notificationService.countUnread(userId));
    }

    @PatchMapping("/notifications/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id) {
        return NotificationResponse.from(notificationService.markRead(id));
    }
}
