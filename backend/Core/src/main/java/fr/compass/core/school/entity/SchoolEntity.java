package fr.compass.core.school.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "schools")
public class SchoolEntity extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "image")
    private String image;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "domains", columnDefinition = "TEXT[]")
    private String[] domains;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "rating_avg", nullable = false)
    private Float ratingAvg = 0f;

    @Column(name = "review_count", nullable = false)
    private Integer reviewCount = 0;

    @Column(name = "rating_courses_avg")
    private Float ratingCoursesAvg;

    @Column(name = "rating_job_market_avg")
    private Float ratingJobMarketAvg;

    @Column(name = "rating_teaching_avg")
    private Float ratingTeachingAvg;

    @Column(name = "rating_workload_avg")
    private Float ratingWorkloadAvg;

    @Column(name = "rating_faculty_avg")
    private Float ratingFacultyAvg;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "key_points", columnDefinition = "TEXT[]")
    private String[] keyPoints;
}
