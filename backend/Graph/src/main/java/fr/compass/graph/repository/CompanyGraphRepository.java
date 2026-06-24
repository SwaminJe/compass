package fr.compass.graph.repository;

import fr.compass.graph.dto.CompanyRequest;
import fr.compass.graph.dto.CompanyResponse;
import fr.compass.graph.entity.Company;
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
        Company company = new Company();
        company.setId(request.getId());
        company.setName(request.getName());
        company.setRatingAvg(request.getRatingAvg() != null ? request.getRatingAvg() : 0.0f);
        company.setReviewCount(request.getReviewCount() != null ? request.getReviewCount() : 0);
        sessionFactory.openSession().save(company);
        return toResponse(company);
    }

    public Collection<CompanyResponse> findAll() {
        List<CompanyResponse> responses = new ArrayList<>();
        for (Company company : sessionFactory.openSession().loadAll(Company.class)) {
            responses.add(toResponse(company));
        }
        return responses;
    }

    public CompanyResponse findById(String id) {
        Company company = sessionFactory.openSession().load(Company.class, id);
        if (company == null) throw new WebApplicationException("Company not found", 404);
        return toResponse(company);
    }

    public CompanyResponse updateStats(String id, Float ratingAvg, Integer reviewCount) {
        Company company = sessionFactory.openSession().load(Company.class, id);
        if (company == null) throw new WebApplicationException("Company not found", 404);
        if (ratingAvg != null) company.setRatingAvg(ratingAvg);
        if (reviewCount != null) company.setReviewCount(reviewCount);
        sessionFactory.openSession().save(company);
        return toResponse(company);
    }

    private CompanyResponse toResponse(Company company) {
        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .ratingAvg(company.getRatingAvg())
                .reviewCount(company.getReviewCount())
                .build();
    }
}