package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.bonatiu.internship.entity.Skill;

import java.util.Optional;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    Optional<Skill> findByNameIgnoreCase(String name);
}
