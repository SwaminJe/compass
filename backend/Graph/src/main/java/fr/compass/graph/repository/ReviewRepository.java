package fr.compass.graph.repository;

import fr.compass.graph.dto.ReviewRequest;
import fr.compass.graph.entity.Company;
import fr.compass.graph.entity.Review;
import fr.compass.graph.entity.School;
import fr.compass.graph.entity.Student;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.WebApplicationException;
import org.neo4j.ogm.session.Session;
import org.neo4j.ogm.session.SessionFactory;

import java.util.Collection;
import java.util.Map;

@ApplicationScoped
public class ReviewRepository {

    private final SessionFactory sessionFactory;

    ReviewRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void create(String uid, String name, String schoolName, ReviewRequest request) {
        Session session = sessionFactory.openSession();

        Company company = session.load(Company.class, request.getCompanyId());
        School school = session.load(School.class, request.getSchoolId());

        if (company == null) throw new WebApplicationException("Company not found", 404);
        if (school == null) throw new WebApplicationException("School not found", 404);

        Student student = session.load(Student.class, uid);
        if (student == null) {
            student = new Student();
            student.setUid(uid);
        }

        student.setSchool(school);

        Review review = new Review();
        review.setStudent(student);
        review.setCompany(company);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        review.setYear(request.getYear());

        student.getReviews().add(review);
        session.save(student);
    }

    public Collection<Review> findByCompany(Long companyId) {
        return (Collection<Review>) sessionFactory.openSession().   query(
                Review.class,
                "MATCH (st:Student)-[r:REVIEWED]->(c:Company) WHERE id(c) = $companyId " +
                        "MATCH (st)-[:STUDIED_AT]->(s:School) RETURN st, r, c, s",
                Map.of("companyId", companyId)
        );
    }

    public Collection<Review> findBySchool(Long schoolId) {
        return (Collection<Review>) sessionFactory.openSession().query(
                Review.class,
                "MATCH (st:Student)-[:STUDIED_AT]->(s:School) WHERE id(s) = $schoolId " +
                        "MATCH (st)-[r:REVIEWED]->(c:Company) RETURN st, r, c, s",
                Map.of("schoolId", schoolId)
        );
    }

    public double getAverageRating(Long companyId) {
        var result = sessionFactory.openSession().query(
                "MATCH (st:Student)-[r:REVIEWED]->(c:Company) WHERE id(c) = $companyId " +
                        "RETURN avg(r.rating) as average",
                Map.of("companyId", companyId)
        );
        var row = result.iterator().next();
        if (row == null) throw new WebApplicationException("Company not found", 404);
        return (double) row.get("average");
    }
}