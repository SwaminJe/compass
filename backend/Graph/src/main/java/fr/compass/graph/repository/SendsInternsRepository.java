package fr.compass.graph.repository;

import fr.compass.graph.dto.SendsInternsRequest;
import fr.compass.graph.dto.SendsInternsResponse;
import fr.compass.graph.entity.CompanyGraph;
import fr.compass.graph.entity.SchoolGraph;
import fr.compass.graph.entity.SendsInterns;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import org.jspecify.annotations.NonNull;
import org.neo4j.ogm.session.Session;
import org.neo4j.ogm.session.SessionFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class SendsInternsRepository {

    @Inject
    SessionFactory sessionFactory;

    public SendsInternsResponse create(SendsInternsRequest request) {
        Session session = sessionFactory.openSession();

        SchoolGraph school = session.load(SchoolGraph.class, request.getSchoolId());
        CompanyGraph company = session.load(CompanyGraph.class, request.getCompanyId());

        if (school == null) throw new WebApplicationException("School not found", 404);
        if (company == null) throw new WebApplicationException("Company not found", 404);

        Iterable<Map<String, Object>> existing = session.query(
                "MATCH (s:SchoolGraph)-[r:SENDS_INTERNS]->(c:CompanyGraph) " +
                        "WHERE id(s) = $schoolId AND id(c) = $companyId RETURN r",
                Map.of("schoolId", request.getSchoolId(), "companyId", request.getCompanyId())
        );

        SendsInterns relation = null;
        for (Map<String, Object> row : existing) {
            relation = (SendsInterns) row.get("r");
            int newWeight = relation.getWeight() + 1;
            relation.setWeight(newWeight);
            break;
        }

        if (relation == null) {
            relation = new SendsInterns();
            relation.setSchool(school);
            relation.setCompany(company);
            relation.setWeight(1);
        }

        session.save(relation);
        return toResponse(relation);
    }

    public Collection<SendsInternsResponse> findByCompany(Long companyId) {
        Iterable<Map<String, Object>> result = sessionFactory.openSession().query(
                "MATCH (s:SchoolGraph)-[r:SENDS_INTERNS]->(c:CompanyGraph) " +
                        "WHERE id(c) = $companyId RETURN s, r, c",
                Map.of("companyId", companyId)
        );
        return getSendsInternsResponses(result);
    }

    public Collection<SendsInternsResponse> findBySchool(Long schoolId) {
        Iterable<Map<String, Object>> result = sessionFactory.openSession().query(
                "MATCH (s:SchoolGraph)-[r:SENDS_INTERNS]->(c:CompanyGraph) " +
                        "WHERE id(s) = $schoolId RETURN s, r, c",
                Map.of("schoolId", schoolId)
        );
        return getSendsInternsResponses(result);
    }

    @NonNull
    private Collection<SendsInternsResponse> getSendsInternsResponses(Iterable<Map<String, Object>> result) {
        List<SendsInternsResponse> responses = new ArrayList<>();
        for (Map<String, Object> row : result) {
            SchoolGraph s = (SchoolGraph) row.get("s");
            CompanyGraph c = (CompanyGraph) row.get("c");
            SendsInterns r = (SendsInterns) row.get("r");
            responses.add(buildResponse(s, c, r));
        }
        return responses;
    }

    private SendsInternsResponse buildResponse(SchoolGraph s, CompanyGraph c, SendsInterns r) {
        return SendsInternsResponse.builder()
                .id(r.getId())
                .schoolId(s.getId())
                .schoolName(s.getName())
                .companyId(c.getId())
                .companyName(c.getName())
                .weight(r.getWeight())
                .build();
    }

    private SendsInternsResponse toResponse(SendsInterns r) {
        return SendsInternsResponse.builder()
                .id(r.getId())
                .schoolId(r.getSchool().getId())
                .schoolName(r.getSchool().getName())
                .companyId(r.getCompany().getId())
                .companyName(r.getCompany().getName())
                .weight(r.getWeight())
                .build();
    }
}