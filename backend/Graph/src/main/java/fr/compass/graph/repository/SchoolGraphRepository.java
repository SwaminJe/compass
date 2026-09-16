package fr.compass.graph.repository;

import fr.compass.graph.dto.SchoolRequest;
import fr.compass.graph.dto.SchoolResponse;
import fr.compass.graph.entity.School;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.neo4j.ogm.session.SessionFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class SchoolGraphRepository {

    @Inject
    SessionFactory sessionFactory;

    public SchoolResponse create(SchoolRequest request) {
        School school = new School();
        school.setId(request.getId() != null ? request.getId() : UUID.randomUUID().toString());
        school.setName(request.getName());
        school.setRatingAvg(request.getRatingAvg() != null ? request.getRatingAvg() : 0.0f);
        school.setReviewCount(request.getReviewCount() != null ? request.getReviewCount() : 0);
        sessionFactory.openSession().save(school);
        return toResponse(school);
    }

    public Collection<SchoolResponse> findAll() {
        List<SchoolResponse> responses = new ArrayList<>();
        for (School school : sessionFactory.openSession().loadAll(School.class)) {
            responses.add(toResponse(school));
        }
        return responses;
    }

    public SchoolResponse findById(String id) {
        School school = sessionFactory.openSession().load(School.class, id);
        if (school == null) throw new WebApplicationException("School not found", 404);
        return toResponse(school);
    }

    public SchoolResponse updateStats(String id, Float ratingAvg, Integer reviewCount) {
        School school = sessionFactory.openSession().load(School.class, id);
        if (school == null) throw new WebApplicationException("School not found", 404);
        if (ratingAvg != null) school.setRatingAvg(ratingAvg);
        if (reviewCount != null) school.setReviewCount(reviewCount);
        sessionFactory.openSession().save(school);
        return toResponse(school);
    }

    public SchoolResponse update(String id, SchoolRequest request) {
        School school = sessionFactory.openSession().load(School.class, id);
        if (school == null) throw new WebApplicationException("School not found", 404);
        if (request.getName() != null) school.setName(request.getName());
        if (request.getRatingAvg() != null) school.setRatingAvg(request.getRatingAvg());
        if (request.getReviewCount() != null) school.setReviewCount(request.getReviewCount());
        sessionFactory.openSession().save(school);
        return toResponse(school);
    }

    public void delete(String id) {
        School school = sessionFactory.openSession().load(School.class, id);
        if (school == null) throw new WebApplicationException("School not found", 404);
        sessionFactory.openSession().delete(school);
    }

    private SchoolResponse toResponse(School school) {
        return SchoolResponse.builder()
                .id(school.getId())
                .name(school.getName())
                .ratingAvg(school.getRatingAvg())
                .reviewCount(school.getReviewCount())
                .build();
    }
}