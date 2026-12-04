package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.bonatiu.internship.entity.JobSource;

import java.util.Optional;

public interface JobSourceRepository extends JpaRepository<JobSource, Long> {
    Optional<JobSource> findByName(String name);
}
