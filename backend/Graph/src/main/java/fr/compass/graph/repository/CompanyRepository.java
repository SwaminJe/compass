package fr.compass.graph.repository;

import fr.compass.graph.entity.Company;
import jakarta.enterprise.context.ApplicationScoped;
import org.neo4j.ogm.session.SessionFactory;

import java.util.Collection;

@ApplicationScoped
public class CompanyRepository {

    private final SessionFactory sessionFactory;

    CompanyRepository(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public Collection<Company> findAll() {
        return sessionFactory.openSession().loadAll(Company.class);
    }

    public Company findById(Long id) {
        return sessionFactory.openSession().load(Company.class, id);
    }

    public Company save(Company company) {
        sessionFactory.openSession().save(company);
        return company;
    }
}