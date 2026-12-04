package ro.bonatiu.internship.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ro.bonatiu.internship.dto.CompanyRequest;
import ro.bonatiu.internship.entity.Company;
import ro.bonatiu.internship.exception.NotFoundException;
import ro.bonatiu.internship.repository.CompanyRepository;

import java.util.List;

@Service                  // "bucătarul": aici stă logica
@RequiredArgsConstructor  // Lombok face constructorul -> Spring "injectează" repository-ul
public class CompanyService {

    private final CompanyRepository companyRepository;

    public List<Company> findAll() {
        return companyRepository.findAll();
    }

    public Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Compania cu id " + id + " nu există"));
    }

    public Company create(CompanyRequest request) {
        // regulă de business: nu permitem două companii cu același nume
        companyRepository.findByName(request.name()).ifPresent(c -> {
            throw new IllegalStateException("Există deja o companie cu numele " + request.name());
        });
        Company company = new Company();
        copyFields(request, company);
        return companyRepository.save(company);
    }

    public Company update(Long id, CompanyRequest request) {
        Company company = findById(id); // aruncă 404 dacă nu există
        copyFields(request, company);
        return companyRepository.save(company);
    }

    public void delete(Long id) {
        Company company = findById(id);
        companyRepository.delete(company);
    }

    private void copyFields(CompanyRequest request, Company company) {
        company.setName(request.name());
        company.setWebsite(request.website());
        company.setCareersUrl(request.careersUrl());
    }
}
