package fr.compass.graph.repository;

import fr.compass.graph.dto.SearchResponse;
import fr.compass.graph.entity.Company;
import fr.compass.graph.entity.School;
import fr.compass.graph.entity.SearchType;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.neo4j.ogm.session.Session;
import org.neo4j.ogm.session.SessionFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class SearchRepository {

    @Inject
    SessionFactory sessionFactory;

    public List<SearchResponse> search(String name, SearchType type) {
        List<SearchResponse> results = new ArrayList<>();
        String lowerName = name.toLowerCase();
        Session session = sessionFactory.openSession();

        if (type == SearchType.COMPANY || type == SearchType.ALL) {
            Iterable<Company> companies = session.query(
                    Company.class,
                    "MATCH (c:Company) WHERE toLower(c.name) STARTS WITH $name RETURN c",
                    Map.of("name", lowerName)
            );
            for (Company c : companies) {
                results.add(mapToResponse(c, "company"));
            }
        }

        if (type == SearchType.SCHOOL || type == SearchType.ALL) {
            Iterable<School> schools = session.query(
                    School.class,
                    "MATCH (s:School) WHERE toLower(s.name) STARTS WITH $name RETURN s",
                    Map.of("name", lowerName)
            );
            for (School s : schools) {
                results.add(mapToResponse(s, "school"));
            }
        }
        return results;
    }

    private SearchResponse mapToResponse(Object entity, String type) {
        if (entity instanceof School s) {
            return SearchResponse.builder()
                    .id(s.getId())
                    .name(s.getName())
                    .ratingAvg(s.getRatingAvg())
                    .reviewCount(s.getReviewCount())
                    .type(type).build();
        } else if (entity instanceof Company c) {
            return SearchResponse.builder()
                    .id(c.getId())
                    .name(c.getName())
                    .ratingAvg(c.getRatingAvg())
                    .reviewCount(c.getReviewCount())
                    .type(type).build();
        }
        return null;
    }
}