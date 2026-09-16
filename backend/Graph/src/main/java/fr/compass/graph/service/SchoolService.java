package fr.compass.graph.service;

import fr.compass.graph.dto.SchoolRequest;
import fr.compass.graph.dto.SchoolResponse;
import fr.compass.graph.repository.SchoolGraphRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Collection;

@ApplicationScoped
public class SchoolService {

    @Inject
    SchoolGraphRepository schoolRepository;

    @Inject
    AuthService authService;

    public SchoolResponse create(String authHeader, SchoolRequest request) {
        authService.verifyAdmin(authHeader);
        return schoolRepository.create(request);
    }

    public Collection<SchoolResponse> findAll() {
        return schoolRepository.findAll();
    }

    public SchoolResponse findById(String id) {
        return schoolRepository.findById(id);
    }

    public SchoolResponse updateStats(String id, String authHeader, SchoolRequest request) {
        authService.verifyUser(authHeader);
        return schoolRepository.updateStats(id, request.getRatingAvg(), request.getReviewCount());
    }

    public SchoolResponse update(String id, String authHeader, SchoolRequest request) {
        authService.verifyAdmin(authHeader);
        return schoolRepository.update(id, request);
    }

    public void delete(String id, String authHeader) {
        authService.verifyAdmin(authHeader);
        schoolRepository.delete(id);
    }
}