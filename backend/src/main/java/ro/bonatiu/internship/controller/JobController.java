package ro.bonatiu.internship.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.bonatiu.internship.dto.JobRequest;
import ro.bonatiu.internship.dto.JobResponse;
import ro.bonatiu.internship.entity.JobLevel;
import ro.bonatiu.internship.service.JobService;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping
    public List<JobResponse> getAll() {
        return jobService.findAll();
    }

    // GET /api/jobs/search?q=java&remote=true&level=INTERNSHIP&skill=React
    @GetMapping("/search")
    public List<JobResponse> search(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) Boolean remote,
                                    @RequestParam(required = false) JobLevel level,
                                    @RequestParam(required = false) String skill,
                                    @RequestParam(defaultValue = "true") boolean onlyOpen) {
        return jobService.search(q, remote, level, skill, onlyOpen);
    }

    @PatchMapping("/{id}/close")
    public JobResponse close(@PathVariable Long id) {
        return jobService.close(id);
    }

    @GetMapping("/{id}")
    public JobResponse getById(@PathVariable Long id) {
        return jobService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobResponse create(@Valid @RequestBody JobRequest request) {
        return jobService.create(request);
    }

    @PutMapping("/{id}")
    public JobResponse update(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        return jobService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        jobService.delete(id);
    }
}
