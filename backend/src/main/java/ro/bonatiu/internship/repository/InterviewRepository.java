package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.bonatiu.internship.entity.Interview;

import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    List<Interview> findByApplicationIdOrderByScheduledAtAsc(Long applicationId);
    void deleteByApplicationId(Long applicationId);
}
