package ro.bonatiu.internship.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.bonatiu.internship.dto.ApplicationResponse;
import ro.bonatiu.internship.dto.ExtractRequest;
import ro.bonatiu.internship.dto.JobResponse;
import ro.bonatiu.internship.dto.PrepQuestionResponse;
import ro.bonatiu.internship.service.AiService;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AiController {

    private final AiService aiService;

    @PostMapping("/applications/{id}/analyze")
    public ApplicationResponse analyze(@PathVariable Long id) {
        return ApplicationResponse.from(aiService.analyzeMatch(id));
    }

    @PostMapping("/applications/{id}/prep")
    public List<PrepQuestionResponse> generatePrep(@PathVariable Long id) {
        return aiService.generatePrepQuestions(id).stream().map(PrepQuestionResponse::from).toList();
    }

    @GetMapping("/applications/{id}/prep")
    public List<PrepQuestionResponse> getPrep(@PathVariable Long id) {
        return aiService.getPrepQuestions(id).stream().map(PrepQuestionResponse::from).toList();
    }

    @PostMapping("/jobs/extract")
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse extract(@Valid @RequestBody ExtractRequest request) {
        return aiService.extractAndCreateJob(request.text());
    }
}
