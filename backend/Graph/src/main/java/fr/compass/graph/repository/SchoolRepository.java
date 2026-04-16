package fr.compass.graph.repository;

import fr.compass.graph.entity.School;
import jakarta.enterprise.context.ApplicationScoped;
import org.neo4j.ogm.session.SessionFactory;

import java.util.Collection;

@ApplicationScoped
public class SchoolRepository {

    private final SessionFactory sessionFactory;

    SchoolRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Collection<School> findAll() {
        return sessionFactory.openSession().loadAll(School.class);
    }

    public School findById(Long id) {
        return sessionFactory.openSession().load(School.class, id);
    }

    public School save(School school) {
        sessionFactory.openSession().save(school);
        return school;
    }
}