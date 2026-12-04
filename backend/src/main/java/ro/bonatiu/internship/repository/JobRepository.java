package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.bonatiu.internship.entity.Job;

public interface JobRepository extends JpaRepository<Job, Long> {
}
