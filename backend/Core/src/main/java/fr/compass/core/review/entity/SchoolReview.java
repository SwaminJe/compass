package fr.compass.core.review.entity;

import fr.compass.core.school.entity.SchoolEntity;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.CollectionId;

import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "school_reviews")
public class SchoolReview extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "review_id", nullable = false, unique = true)
    private ReviewEntity review;

    @ManyToOne
    @JoinColumn(name = "school_id", nullable = false)
    private SchoolEntity school;

    @Column(name = "program")
    private String program;

    @Column(name = "rating_courses", nullable = false)
    private Float ratingCourses;

    @Column(name = "rating_job_market")
    private Float ratingJobMmarket;

    @Column(name = "rating_teaching")
    private Float ratingTeaching;

    @Column(name = "rating_workload")
    private Float ratingWorkload;

    @Column(name = "rating_faculty")
    private Float ratingFaculty;
}
