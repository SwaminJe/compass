package fr.compass.graph.repository;

import fr.compass.graph.dto.SchoolRequest;
import fr.compass.graph.dto.SchoolResponse;
import fr.compass.graph.entity.SchoolGraph;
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
        SchoolGraph school = new SchoolGraph();
        school.setName(request.getName());
        sessionFactory.openSession().save(school);
        return toResponse(school);
    }

    public Collection<SchoolResponse> findAll() {
        List<SchoolResponse> responses = new ArrayList<>();
        for (SchoolGraph school : sessionFactory.openSession().loadAll(SchoolGraph.class)) {
            responses.add(toResponse(school));
        }
        return responses;
    }

    public SchoolResponse findById(Long id) {
        SchoolGraph school = sessionFactory.openSession().load(SchoolGraph.class, id);
        if (school == null) throw new WebApplicationException("School not found", 404);
        return toResponse(school);
    }

    public SchoolResponse updateStats(Long id, Float ratingAvg, Integer reviewCount) {
        SchoolGraph school = sessionFactory.openSession().load(SchoolGraph.class, id);
        if (school == null) throw new WebApplicationException("School not found", 404);
        if (ratingAvg != null) school.setRatingAvg(ratingAvg);
        if (reviewCount != null) school.setReviewCount(reviewCount);
        sessionFactory.openSession().save(school);
        return toResponse(school);
    }

    private SchoolResponse toResponse(SchoolGraph school) {
        return SchoolResponse.builder()
                .id(school.getId())
                .name(school.getName())
                .ratingAvg(school.getRatingAvg())
                .reviewCount(school.getReviewCount())
                .build();
    }
}