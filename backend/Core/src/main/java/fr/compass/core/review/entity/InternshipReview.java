package fr.compass.core.review.entity;

import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.school.entity.SchoolEntity;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "internship_reviews")
public class InternshipReview extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "review_id", nullable = false, unique = true)
    private  ReviewEntity review;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyEntity company;

    @ManyToOne
    @JoinColumn(name = "school_id")
    private SchoolEntity school;

    @Column(name = "position", nullable = false)
    private String position;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private InternshipType type;

    @Column(name = "duration_weeks", nullable = false)
    private Integer durationWeeks;

    @Column(name = "search_duration_weeks")
    private Integer searchDurationWeeks;

    @Column(name = "rating_atmosphere", nullable = false)
    private Float ratingAtmosphere;

    @Column(name = "rating_supervision")
    private Float ratingSupervision;

    @Column(name = "ratingTasks")
    private Float ratingTasks;

    @Enumerated(EnumType.STRING)
    @Column(name = "salary_range")
    private SalaryRange salaryRange;

    public enum InternshipType {
        stage, alternance
    }

    public enum SalaryRange {
        none,
        less_than_500,
        between_500_and_800,
        between_800_and_1200,
        between_1200_and_1500,
        more_than_1500
    }
}
