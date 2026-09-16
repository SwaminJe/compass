package fr.compass.graph.service;

import fr.compass.graph.dto.CompanyRequest;
import fr.compass.graph.dto.CompanyResponse;
import fr.compass.graph.repository.CompanyGraphRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Collection;

@ApplicationScoped
public class CompanyService {

    @Inject
    CompanyGraphRepository companyRepository;

    @Inject
    AuthService authService;

    public CompanyResponse create(String authHeader, CompanyRequest request) {
        authService.verifyAdmin(authHeader);
        return companyRepository.create(request);
    }

    public Collection<CompanyResponse> findAll() {
        return companyRepository.findAll();
    }

    public CompanyResponse findById(String id) {
        return companyRepository.findById(id);
    }

    public CompanyResponse updateStats(String id, String authHeader, CompanyRequest request) {
        authService.verifyUser(authHeader);
        return companyRepository.updateStats(id, request.getRatingAvg(), request.getReviewCount());
    }

    public CompanyResponse update(String id, String authHeader, CompanyRequest request) {
        authService.verifyAdmin(authHeader);
        return companyRepository.update(id, request);
    }

    public void delete(String id, String authHeader) {
        authService.verifyAdmin(authHeader);
        companyRepository.delete(id);
    }
}