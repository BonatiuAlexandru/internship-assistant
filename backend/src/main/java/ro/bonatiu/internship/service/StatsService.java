package ro.bonatiu.internship.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ro.bonatiu.internship.dto.JobResponse;
import ro.bonatiu.internship.dto.MatchResponse;
import ro.bonatiu.internship.entity.ApplicationStage;
import ro.bonatiu.internship.repository.ApplicationRepository;
import ro.bonatiu.internship.repository.MatchRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final ApplicationRepository applicationRepository;
    private final MatchRepository matchRepository;
    private final JobService jobService;
    private final UserService userService;

    // COMPLEX #4 (custom query): joburile potrivite pentru utilizator, cu procent de potrivire
    public List<MatchResponse> matchesForUser(Long userId) {
        userService.findById(userId);
        return matchRepository.findMatchesForUser(userId).stream()
                .map(row -> {
                    Long jobId = ((Number) row[0]).longValue();
                    int required = ((Number) row[1]).intValue();
                    int matched = ((Number) row[2]).intValue();
                    JobResponse job = jobService.findById(jobId);
                    return new MatchResponse(job, required, matched, matched * 100 / required);
                })
                .toList();
    }

    // COMPLEX #5 (custom query): câte aplicații ai în fiecare etapă
    public Map<String, Long> stageStats(Long userId) {
        userService.findById(userId);
        Map<String, Long> result = new LinkedHashMap<>();
        for (ApplicationStage stage : ApplicationStage.values()) {
            result.put(stage.name(), 0L); // pornim toate de la 0, ca să apară și etapele goale
        }
        for (Object[] row : applicationRepository.countByStageForUser(userId)) {
            result.put(((ApplicationStage) row[0]).name(), ((Number) row[1]).longValue());
        }
        return result;
    }

    // COMPLEX #6 (custom query): top companii după numărul de aplicații (toți utilizatorii)
    public List<Map<String, Object>> topCompanies(int limit) {
        return applicationRepository.topCompanies(limit).stream()
                .map(row -> Map.<String, Object>of("company", row[0], "applications", ((Number) row[1]).longValue()))
                .toList();
    }
}
