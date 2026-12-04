package ro.bonatiu.internship.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.bonatiu.internship.dto.ApplicationRequest;
import ro.bonatiu.internship.dto.InterviewRequest;
import ro.bonatiu.internship.entity.*;
import ro.bonatiu.internship.exception.NotFoundException;
import ro.bonatiu.internship.repository.ApplicationRepository;
import ro.bonatiu.internship.repository.InterviewRepository;
import ro.bonatiu.internship.repository.PrepQuestionRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static ro.bonatiu.internship.entity.ApplicationStage.*;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    // Ce etape pot urma după fiecare etapă (un mic "automat cu stări").
    // Ex: din SAVED poți trece în APPLIED sau REJECTED, dar nu direct în OFFER.
    private static final Map<ApplicationStage, Set<ApplicationStage>> ALLOWED = Map.of(
            SAVED, Set.of(APPLIED, REJECTED),
            APPLIED, Set.of(INTERVIEW, REJECTED),
            INTERVIEW, Set.of(OFFER, REJECTED),
            OFFER, Set.of(),
            REJECTED, Set.of()
    );

    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final PrepQuestionRepository prepQuestionRepository;
    private final UserService userService;
    private final JobService jobService;
    private final NotificationService notificationService;

    public List<Application> findForUser(Long userId) {
        userService.findById(userId);
        return applicationRepository.findByUserIdOrderByUpdatedAtDesc(userId);
    }

    public Application findById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Aplicația cu id " + id + " nu există"));
    }

    // COMPLEX #1: salvează un job în lista utilizatorului, cu verificări
    public Application save(Long userId, ApplicationRequest request) {
        User user = userService.findById(userId);
        Job job = jobService.getJob(request.jobId());
        if (!job.isOpen()) {
            throw new IllegalStateException("Jobul nu mai este deschis");
        }
        applicationRepository.findByUserIdAndJobId(userId, job.getId()).ifPresent(a -> {
            throw new IllegalStateException("Ai salvat deja acest job");
        });
        Application application = new Application();
        application.setUser(user);
        application.setJob(job);
        application.setNotes(request.notes());
        return applicationRepository.save(application);
    }

    // COMPLEX #2: mută aplicația în altă etapă, verifică dacă trecerea e permisă
    // și trimite notificare live (WebSocket)
    public Application changeStage(Long id, ApplicationStage newStage) {
        Application application = findById(id);
        ApplicationStage current = application.getStage();
        if (!ALLOWED.get(current).contains(newStage)) {
            throw new IllegalStateException("Nu poți trece din " + current + " în " + newStage);
        }
        application.setStage(newStage);
        application.setUpdatedAt(LocalDateTime.now());
        Application saved = applicationRepository.save(application);

        notificationService.notify(application.getUser(), application.getJob(),
                messageFor(newStage, application.getJob()));
        return saved;
    }

    public Application updateNotes(Long id, String notes) {
        Application application = findById(id);
        application.setNotes(notes);
        application.setUpdatedAt(LocalDateTime.now());
        return applicationRepository.save(application);
    }

    @Transactional
    public void delete(Long id) {
        Application application = findById(id);
        interviewRepository.deleteByApplicationId(id);
        prepQuestionRepository.deleteByApplicationId(id);
        applicationRepository.delete(application);
    }

    // ---- interviuri ----

    public List<Interview> getInterviews(Long applicationId) {
        findById(applicationId);
        return interviewRepository.findByApplicationIdOrderByScheduledAtAsc(applicationId);
    }

    // COMPLEX #3: programarea unui interviu mută automat aplicația în etapa INTERVIEW
    public Interview addInterview(Long applicationId, InterviewRequest request) {
        Application application = findById(applicationId);
        if (application.getStage() == REJECTED || application.getStage() == OFFER) {
            throw new IllegalStateException("Aplicația e închisă (" + application.getStage() + ")");
        }
        if (application.getStage() == SAVED) {
            throw new IllegalStateException("Aplică întâi la job (etapa APPLIED), apoi programează interviul");
        }
        if (application.getStage() == APPLIED) {
            changeStage(applicationId, INTERVIEW);
        }
        Interview interview = new Interview();
        interview.setApplication(application);
        interview.setScheduledAt(request.scheduledAt());
        interview.setType(request.type());
        interview.setNotes(request.notes());
        interview.setResult(request.result());
        return interviewRepository.save(interview);
    }

    public void deleteInterview(Long interviewId) {
        interviewRepository.deleteById(interviewId);
    }

    private String messageFor(ApplicationStage stage, Job job) {
        String where = job.getTitle() + " la " + job.getCompany().getName();
        return switch (stage) {
            case APPLIED -> "Ai aplicat la " + where + ". Succes!";
            case INTERVIEW -> "Ai interviu pentru " + where + ". Pregătește-te!";
            case OFFER -> "Felicitări! Ai primit o ofertă pentru " + where;
            case REJECTED -> "Aplicația pentru " + where + " a fost respinsă. Mergi mai departe!";
            case SAVED -> "Ai salvat " + where;
        };
    }
}
