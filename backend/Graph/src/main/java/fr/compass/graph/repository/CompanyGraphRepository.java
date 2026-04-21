package fr.compass.graph.repository;

import fr.compass.graph.dto.CompanyRequest;
import fr.compass.graph.dto.CompanyResponse;
import fr.compass.graph.entity.CompanyGraph;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.neo4j.ogm.session.SessionFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@ApplicationScoped
public class CompanyGraphRepository {

    @Inject
    SessionFactory sessionFactory;

    public CompanyResponse create(CompanyRequest request) {
        CompanyGraph company = new CompanyGraph();
        company.setName(request.getName());
        sessionFactory.openSession().save(company);
        return toResponse(company);
    }

    public Collection<CompanyResponse> findAll() {
        List<CompanyResponse> responses = new ArrayList<>();
        for (CompanyGraph company : sessionFactory.openSession().loadAll(CompanyGraph.class)) {
            responses.add(toResponse(company));
        }
        return responses;
    }

    public CompanyResponse findById(Long id) {
        CompanyGraph company = sessionFactory.openSession().load(CompanyGraph.class, id);
        if (company == null) throw new WebApplicationException("Company not found", 404);
        return toResponse(company);
    }

    public CompanyResponse updateStats(Long id, Float ratingAvg, Integer reviewCount) {
        CompanyGraph company = sessionFactory.openSession().load(CompanyGraph.class, id);
        if (company == null) throw new WebApplicationException("Company not found", 404);
        if (ratingAvg != null) company.setRatingAvg(ratingAvg);
        if (reviewCount != null) company.setReviewCount(reviewCount);
        sessionFactory.openSession().save(company);
        return toResponse(company);
    }

    private CompanyResponse toResponse(CompanyGraph company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .ratingAvg(company.getRatingAvg())
                .reviewCount(company.getReviewCount())
                .build();
    }
}