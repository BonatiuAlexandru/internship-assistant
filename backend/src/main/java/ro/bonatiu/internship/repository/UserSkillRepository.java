package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.bonatiu.internship.entity.UserSkill;

import java.util.List;
import java.util.Optional;

public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {
    List<UserSkill> findByUserId(Long userId);
    Optional<UserSkill> findByUserIdAndSkillId(Long userId, Long skillId);
    void deleteByUserId(Long userId);
}
