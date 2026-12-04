package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.bonatiu.internship.entity.PrepQuestion;

import java.util.List;

public interface PrepQuestionRepository extends JpaRepository<PrepQuestion, Long> {
    List<PrepQuestion> findByApplicationId(Long applicationId);
    void deleteByApplicationId(Long applicationId);
}
