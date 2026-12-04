package ro.bonatiu.internship.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ro.bonatiu.internship.dto.CompanyRequest;
import ro.bonatiu.internship.entity.Company;
import ro.bonatiu.internship.service.CompanyService;

import java.util.List;

@RestController                    // "ospătarul": primește cereri HTTP și răspunde cu JSON
@RequestMapping("/api/companies")  // toate adresele de aici încep cu /api/companies
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping                    // GET /api/companies -> toate companiile
    public List<Company> getAll() {
        return companyService.findAll();
    }

    @GetMapping("/{id}")           // GET /api/companies/5 -> compania cu id 5
    public Company getById(@PathVariable Long id) {
        return companyService.findById(id);
    }

    @PostMapping                   // POST /api/companies -> creează (datele vin în body, ca JSON)
    @ResponseStatus(HttpStatus.CREATED) // răspunde cu 201 Created
    public Company create(@Valid @RequestBody CompanyRequest request) {
        return companyService.create(request);
    }

    @PutMapping("/{id}")           // PUT /api/companies/5 -> modifică
    public Company update(@PathVariable Long id, @Valid @RequestBody CompanyRequest request) {
        return companyService.update(id, request);
    }

    @DeleteMapping("/{id}")        // DELETE /api/companies/5 -> șterge
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204: gata, nimic de returnat
    public void delete(@PathVariable Long id) {
        companyService.delete(id);
    }
}
