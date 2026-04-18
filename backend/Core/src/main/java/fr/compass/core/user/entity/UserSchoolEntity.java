package fr.compass.core.user.entity;

import fr.compass.core.school.entity.SchoolEntity;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "user_schools")
public class UserSchoolEntity extends PanacheEntityBase {
    @EmbeddedId
    private  UserSchoolIdEntity id;

    @ManyToOne
    @MapsId("schoolId")
    @JoinColumn(name = "school_id")
    private SchoolEntity school;

    @Column(name = "date_start")
    private LocalDate dateStart;

    @Column(name = "date_end")
    private LocalDate dateEnd;
}
