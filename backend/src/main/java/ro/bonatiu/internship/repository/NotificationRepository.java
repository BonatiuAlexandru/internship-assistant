package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.bonatiu.internship.entity.Notification;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    long countByUserIdAndReadFalse(Long userId);
}
