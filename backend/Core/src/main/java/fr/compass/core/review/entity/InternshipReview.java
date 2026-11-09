package fr.compass.core.review.entity;

import java.util.UUID;

import fr.compass.core.company.entity.CompanyEntity;
import fr.compass.core.school.entity.SchoolEntity;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "internship_reviews")
public class InternshipReview extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyEntity company;

    @ManyToOne
    @JoinColumn(name = "school_id")
    private SchoolEntity school;

    @Column(name = "position", nullable = false)
    private String position;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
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

    @Column(name = "rating_tasks")
    private Float ratingTasks;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "salary_range")
    private SalaryRange salaryRange;

    @OneToOne
    @JoinColumn(name = "review_id", nullable = false, unique = true)
    private ReviewEntity review;

    public enum InternshipType {
        stage, alternance
    }

    public enum SalaryRange {
        none,
        between_less_than_500,
        between_500_and_800,
        between_800_and_1200,
        between_1200_and_1500,
        more_than_1500
    }
}
