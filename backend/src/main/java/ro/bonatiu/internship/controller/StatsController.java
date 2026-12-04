package ro.bonatiu.internship.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ro.bonatiu.internship.dto.MatchResponse;
import ro.bonatiu.internship.service.StatsService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    // "Pentru tine": joburile potrivite, sortate după procentul de potrivire
    @GetMapping("/users/{userId}/matches")
    public List<MatchResponse> matches(@PathVariable Long userId) {
        return statsService.matchesForUser(userId);
    }

    @GetMapping("/users/{userId}/stats")
    public Map<String, Long> stageStats(@PathVariable Long userId) {
        return statsService.stageStats(userId);
    }

    @GetMapping("/stats/top-companies")
    public List<Map<String, Object>> topCompanies(@RequestParam(defaultValue = "5") int limit) {
        return statsService.topCompanies(limit);
    }
}
