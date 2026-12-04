package ro.bonatiu.internship.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.bonatiu.internship.dto.*;
import ro.bonatiu.internship.service.ApplicationService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    // aplicațiile (joburile salvate) unui utilizator
    @GetMapping("/users/{userId}/applications")
    public List<ApplicationResponse> getForUser(@PathVariable Long userId) {
        return applicationService.findForUser(userId).stream().map(ApplicationResponse::from).toList();
    }

    @PostMapping("/users/{userId}/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse save(@PathVariable Long userId, @Valid @RequestBody ApplicationRequest request) {
        return ApplicationResponse.from(applicationService.save(userId, request));
    }

    @GetMapping("/applications/{id}")
    public ApplicationResponse getById(@PathVariable Long id) {
        return ApplicationResponse.from(applicationService.findById(id));
    }

    // PATCH = modific doar o parte (aici: doar etapa)
    @PatchMapping("/applications/{id}/stage")
    public ApplicationResponse changeStage(@PathVariable Long id, @Valid @RequestBody StageRequest request) {
        return ApplicationResponse.from(applicationService.changeStage(id, request.stage()));
    }

    @PatchMapping("/applications/{id}/notes")
    public ApplicationResponse updateNotes(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ApplicationResponse.from(applicationService.updateNotes(id, body.get("notes")));
    }

    @DeleteMapping("/applications/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        applicationService.delete(id);
    }

    // ---- interviuri ----

    @GetMapping("/applications/{id}/interviews")
    public List<InterviewResponse> getInterviews(@PathVariable Long id) {
        return applicationService.getInterviews(id).stream().map(InterviewResponse::from).toList();
    }

    @PostMapping("/applications/{id}/interviews")
    @ResponseStatus(HttpStatus.CREATED)
    public InterviewResponse addInterview(@PathVariable Long id, @Valid @RequestBody InterviewRequest request) {
        return InterviewResponse.from(applicationService.addInterview(id, request));
    }

    @DeleteMapping("/interviews/{interviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteInterview(@PathVariable Long interviewId) {
        applicationService.deleteInterview(interviewId);
    }
}
