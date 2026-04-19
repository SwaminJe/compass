package fr.compass.graph.repository;

import fr.compass.graph.entity.CompanyGraph;
import jakarta.enterprise.context.ApplicationScoped;
import org.neo4j.ogm.session.SessionFactory;

import java.util.Collection;

@ApplicationScoped
public class CompanyGraphRepository {

    private final SessionFactory sessionFactory;

    CompanyGraphRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Collection<CompanyGraph> findAll() {
        return sessionFactory.openSession().loadAll(CompanyGraph.class);
    }

    public CompanyGraph findById(Long id) {
        return sessionFactory.openSession().load(CompanyGraph.class, id);
    }

    public CompanyGraph save(CompanyGraph company) {
        sessionFactory.openSession().save(company);
        return company;
    }

    public void delete(Long id) {
        CompanyGraph company = findById(id);
        if (company != null) {
            sessionFactory.openSession().delete(company);
        }
    }
}