package fr.compass.core.search.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;
import java.util.UUID;

/**
 * Read-only entity mapping the global_search_view SQL view.
 */
@Data
@Entity
@Immutable
@Table(name = "global_search_view")
public class SearchEntity {

    @Id
    private UUID id;

    private String name;
    private String city;
    private String image;
    private String description;
    private String type;

    @Column(name = "tags", columnDefinition = "text[]")
    private String[] tags;

    @Column(name = "rating_avg")
    private Float ratingAvg;

    @Column(name = "review_count")
    private Integer reviewCount;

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

    @Column(name = "rating_atmosphere_avg")
    private Float ratingAtmosphereAvg;

    @Column(name = "rating_supervision_avg")
    private Float ratingSupervisionAvg;

    @Column(name = "rating_tasks_avg")
    private Float ratingTasksAvg;
}