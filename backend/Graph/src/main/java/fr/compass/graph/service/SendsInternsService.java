package fr.compass.graph.service;

import fr.compass.graph.dto.SendsInternsRequest;
import fr.compass.graph.dto.SendsInternsResponse;
import fr.compass.graph.repository.SendsInternsRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.Collection;

@ApplicationScoped
public class SendsInternsService {

    @Inject
    SendsInternsRepository sendsInternsRepository;

    @Inject
    AuthService authService;

    public SendsInternsResponse create(String authHeader, SendsInternsRequest request) {
        authService.verifyToken(authHeader);
        return sendsInternsRepository.create(request);
    }

    public Collection<SendsInternsResponse> findByCompany(String companyId) {
        return sendsInternsRepository.findByCompany(companyId);
    }

    public Collection<SendsInternsResponse> findBySchool(String schoolId) {
        return sendsInternsRepository.findBySchool(schoolId);
    }
}