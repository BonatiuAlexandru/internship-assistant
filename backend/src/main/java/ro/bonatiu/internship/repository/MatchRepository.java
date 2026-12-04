package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ro.bonatiu.internship.entity.Job;

import java.util.List;

public interface MatchRepository extends JpaRepository<Job, Long> {

    // CUSTOM QUERY #3 (SQL nativ): joburile deschise, sortate după câte competențe
    // cerute are utilizatorul. Rezultat: job_id, competențe cerute, competențe pe care le am.
    @Query(value = """
            SELECT j.id AS job_id,
                   COUNT(js.skill_id) AS required_skills,
                   COUNT(us.skill_id) AS matched_skills
            FROM jobs j
            JOIN job_skills js ON js.job_id = j.id
            LEFT JOIN user_skills us ON us.skill_id = js.skill_id AND us.user_id = :userId
            WHERE j.open = true
            GROUP BY j.id
            HAVING COUNT(us.skill_id) > 0
            ORDER BY (COUNT(us.skill_id) * 1.0 / COUNT(js.skill_id)) DESC, j.id DESC
            """, nativeQuery = true)
    List<Object[]> findMatchesForUser(Long userId);
}
