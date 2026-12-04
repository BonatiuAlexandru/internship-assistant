package ro.bonatiu.internship.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ro.bonatiu.internship.dto.NotificationResponse;
import ro.bonatiu.internship.entity.Job;
import ro.bonatiu.internship.entity.Notification;
import ro.bonatiu.internship.entity.User;
import ro.bonatiu.internship.exception.NotFoundException;
import ro.bonatiu.internship.repository.JobSkillRepository;
import ro.bonatiu.internship.repository.NotificationRepository;
import ro.bonatiu.internship.repository.UserSkillRepository;
import ro.bonatiu.internship.websocket.NotificationSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserSkillRepository userSkillRepository;
    private final JobSkillRepository jobSkillRepository;
    private final NotificationSocketHandler socketHandler;
    private final ObjectMapper objectMapper;

    // Salvează notificarea în baza de date ȘI o trimite live prin WebSocket
    public Notification notify(User user, Job job, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setJob(job);
        notification.setMessage(message);
        Notification saved = notificationRepository.save(notification);
        socketHandler.sendToUser(user.getId(),
                objectMapper.writeValueAsString(NotificationResponse.from(saved)));
        return saved;
    }

    // Când apare un job nou: anunță toți utilizatorii care au cel puțin o competență cerută
    public void notifyMatchingUsers(Job job) {
        Set<Long> jobSkillIds = jobSkillRepository.findByJobId(job.getId()).stream()
                .map(js -> js.getSkill().getId())
                .collect(Collectors.toSet());
        if (jobSkillIds.isEmpty()) return;

        userSkillRepository.findAll().stream()
                .filter(us -> jobSkillIds.contains(us.getSkill().getId()))
                .map(us -> us.getUser())
                .collect(Collectors.toMap(User::getId, u -> u, (a, b) -> a))
                .values()
                .forEach(user -> notify(user, job,
                        "Job nou potrivit pentru tine: " + job.getTitle() + " la " + job.getCompany().getName()));
    }

    public List<Notification> findForUser(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public long countUnread(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    public Notification markRead(Long id) {
        Notification n = notificationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Notificarea cu id " + id + " nu există"));
        n.setRead(true);
        return notificationRepository.save(n);
    }
}
