package fr.compass.core.user.entity;

import fr.compass.core.company.entity.CompanyEntity;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "user_companies")
public class UserCompanyEntity extends PanacheEntityBase {
    @EmbeddedId
    private  UserCompanyIdEntity id;

    @ManyToOne
    @MapsId("companyId")
    @JoinColumn(name = "company_id")
    private CompanyEntity company;

    @Column(name = "date_start")
    private LocalDate dateStart;

    @Column(name = "date_end")
    private LocalDate dateEnd;
}
