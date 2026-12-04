package ro.bonatiu.internship.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ro.bonatiu.internship.entity.Company;

import java.util.Optional;

// Spring Data JPA scrie singur implementarea: save, findById, findAll, deleteById...
public interface CompanyRepository extends JpaRepository<Company, Long> {

    // Spring "citește" numele metodei și generează SQL-ul: SELECT * FROM companies WHERE name = ?
    Optional<Company> findByName(String name);
}
