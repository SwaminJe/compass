package fr.compass.graph.service;

import fr.compass.graph.dto.SchoolRequest;
import fr.compass.graph.dto.SchoolResponse;
import fr.compass.graph.entity.School;
import fr.compass.graph.repository.SchoolRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;

import java.util.Collection;
import java.util.stream.Collectors;

@ApplicationScoped
public class SchoolService {

    @Inject
    SchoolRepository schoolRepository;

    @Inject
    AuthService authService;

    public SchoolResponse create(String authHeader, SchoolRequest request) {
        authService.verifyToken(authHeader);
        School school = new School();
        school.setName(request.getName());
        school.setCity(request.getCity());
        school.setCountry(request.getCountry());
        return toResponse(schoolRepository.save(school));
    }

    public Collection<SchoolResponse> findAll() {
        return schoolRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public SchoolResponse findById(Long id) {
        School school = schoolRepository.findById(id);
        if (school == null) throw new WebApplicationException("School not found", 404);
        return toResponse(school);
    }

    private SchoolResponse toResponse(School school) {
        return SchoolResponse.builder()
                .id(school.getId())
                .name(school.getName())
                .city(school.getCity())
                .country(school.getCountry())
                .build();
    }
}