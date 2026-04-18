package fr.compass.graph.repository;

import fr.compass.graph.entity.SchoolGraph;
import jakarta.enterprise.context.ApplicationScoped;
import org.neo4j.ogm.session.SessionFactory;

import java.util.Collection;

@ApplicationScoped
public class SchoolGraphRepository {

    private final SessionFactory sessionFactory;

    SchoolGraphRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Collection<SchoolGraph> findAll() {
        return sessionFactory.openSession().loadAll(SchoolGraph.class);
    }

    public SchoolGraph findById(Long id) {
        return sessionFactory.openSession().load(SchoolGraph.class, id);
    }

    public SchoolGraph save(SchoolGraph school) {
        sessionFactory.openSession().save(school);
        return school;
    }

    public void delete(Long id) {
        SchoolGraph school = findById(id);
        if (school != null) {
            sessionFactory.openSession().delete(school);
        }
    }
}