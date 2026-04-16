package fr.compass.graph.service;

import fr.compass.graph.dto.CompanyRequest;
import fr.compass.graph.dto.CompanyResponse;
import fr.compass.graph.entity.Company;
import fr.compass.graph.repository.CompanyRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;

import java.util.Collection;
import java.util.stream.Collectors;

@ApplicationScoped
public class CompanyService {

    @Inject
    CompanyRepository companyRepository;

    @Inject
    AuthService authService;

    public CompanyResponse create(String authHeader, CompanyRequest request) {
        authService.verifyToken(authHeader);
        Company company = new Company();
        company.setName(request.getName());
        company.setSector(request.getSector());
        company.setCity(request.getCity());
        company.setCountry(request.getCountry());
        return toResponse(companyRepository.save(company));
    }

    public Collection<CompanyResponse> findAll() {
        return companyRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CompanyResponse findById(Long id) {
        Company company = companyRepository.findById(id);
        if (company == null) throw new WebApplicationException("Company not found", 404);
        return toResponse(company);
    }

    private CompanyResponse toResponse(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .sector(company.getSector())
                .city(company.getCity())
                .country(company.getCountry())
                .build();
    }
}