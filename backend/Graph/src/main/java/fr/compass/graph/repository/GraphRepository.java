package fr.compass.graph.repository;

import fr.compass.graph.entity.CompanyGraph;
import fr.compass.graph.entity.SchoolGraph;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import org.neo4j.ogm.session.Session;
import org.neo4j.ogm.session.SessionFactory;

import java.util.Collection;
import java.util.Map;

@ApplicationScoped
public class GraphRepository {
    private final SessionFactory sessionFactory;

    GraphRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Collection<CompanyGraph> findCompaniesBySchool(Long schoolId) {
        return (Collection<CompanyGraph>) sessionFactory.openSession().query(
                CompanyGraph.class,
                "MATCH (s:School)-[r:SENDS_INTERNS]->(c:Company) " +
                        "WHERE id(s) = $schoolId " +
                        "RETURN c, r ORDER BY r.weight DESC",
                Map.of("schoolId", schoolId)
        );
    }

    public Collection<SchoolGraph> findSchoolsByCompany(Long companyId) {
        return (Collection<SchoolGraph>) sessionFactory.openSession().query(
                SchoolGraph.class,
                "MATCH (s:School)-[r:SENDS_INTERNS]->(c:Company) " +
                        "WHERE id(c) = $companyId " +
                        "RETURN s, r ORDER BY r.weright DESC",
                        Map.of("companyId", companyId)
        );
    }

    public void incrementWeight(Long schoolId, Long companyId) {
        Session session = sessionFactory.openSession();

        SchoolGraph school = session.load(SchoolGraph.class, schoolId);
        CompanyGraph company = session.load(CompanyGraph.class, companyId);

        if (school == null) throw new WebApplicationException("School not found", 404);
        if (company == null) throw new WebApplicationException("Company not found", 404);

        session.query(
                "MATCH (s:School), (c:Company) " +
                        "WHERE id(s) = $schoolId AND id(c) = $companyId " +
                        "MERGE (s)-[r:SENDS_INTERNS]->(c) " +
                        "ON CREATE SET r.weight = 1 ",
                        Map.of("schoolId", schoolId, "companyId", companyId)
        );
    }

    public void decrementWeight(Long schoolId, Long companyId) {
        sessionFactory.openSession().query(
                "MATCH (s:School)-[r:SENDS_INTERNS]->(c:Company) " +
                        "WHERE id(s) = $schoolId and id(c) = $sompanyId " +
                        "SET r.weight = r.weight - 1 " +
                        "WITH r WHERE r.weight <= 0 DELETE r",
                Map.of("schoolId", schoolId, "companyId", companyId)
        );
    }

    public void updateSchoolStats(Long schoolId, Float ratingAvg, Integer reviewCount) {
        sessionFactory.openSession().query(
                "MATCH (s:School) WHERE id(s) = $schoolId " +
                        "SET s.ratingAvg = $ratingAvg, s.reviewCount = $reviewCount",
                Map.of("schoolId", schoolId, "ratingAvg", ratingAvg, "reviewCount", reviewCount)
        );
    }

    public void updateCompanyStats(Long companyId, Float ratingAvg, Integer reviewCount) {
        sessionFactory.openSession().query(
                "MATCH (c:Company) WHERE id(c) = $companyId " +
                        "SET c.ratingAvg = $ratingAvg, c.reviewCount = $reviewCount",
                Map.of("companyId", companyId, "ratingAvg", ratingAvg, "reviewCount", reviewCount)
        );
    }
}