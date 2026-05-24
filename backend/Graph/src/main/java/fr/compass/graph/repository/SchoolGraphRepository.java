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

@ApplicationScoped
public class SchoolGraphRepository {

    @Inject
    SessionFactory sessionFactory;

    public SchoolResponse create(SchoolRequest request) {
        School school = new School();
        school.setName(request.getName());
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

    public SchoolResponse findById(Long id) {
        School school = sessionFactory.openSession().load(School.class, id);
        if (school == null) throw new WebApplicationException("School not found", 404);
        return toResponse(school);
    }

    public SchoolResponse updateStats(Long id, Float ratingAvg, Integer reviewCount) {
        School school = sessionFactory.openSession().load(School.class, id);
        if (school == null) throw new WebApplicationException("School not found", 404);
        if (ratingAvg != null) school.setRatingAvg(ratingAvg);
        if (reviewCount != null) school.setReviewCount(reviewCount);
        sessionFactory.openSession().save(school);
        return toResponse(school);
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