package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ro.bonatiu.internship.entity.Application;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByUserIdOrderByUpdatedAtDesc(Long userId);

    Optional<Application> findByUserIdAndJobId(Long userId, Long jobId);

    boolean existsByJobId(Long jobId);

    // CUSTOM QUERY #1 (JPQL - SQL scris pe clase Java, nu pe tabele):
    // câte aplicații are utilizatorul în fiecare etapă
    @Query("""
            SELECT a.stage, COUNT(a)
            FROM Application a
            WHERE a.user.id = :userId
            GROUP BY a.stage
            """)
    List<Object[]> countByStageForUser(Long userId);

    // CUSTOM QUERY #2 (SQL nativ PostgreSQL): top companii după numărul de aplicații
    @Query(value = """
            SELECT c.name AS company, COUNT(a.id) AS applications
            FROM companies c
            JOIN jobs j ON j.company_id = c.id
            JOIN applications a ON a.job_id = j.id
            GROUP BY c.name
            ORDER BY applications DESC
            LIMIT :limit
            """, nativeQuery = true)
    List<Object[]> topCompanies(int limit);
}
