package fr.compass.core.company.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = false)
@Entity
@Table(name = "companies")
public class CompanyEntity extends PanacheEntityBase {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name= "image")
    private String image;

    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "sector")
    private String sector;

    @Column(name = "siren", unique = true)
    private String siren;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "rating_avg", nullable = false)
    private Float ratingAvg = 0f;

    @Column(name = "review_count", nullable = false)
    private Integer reviewCount = 0;

    @Column(name = "rating_atmosphere_avg")
    private Float ratingAtmosphereAvg;

    @Column(name = "rating_supervision_avg")
    private Float ratingSupervisionAvg;

    @Column(name = "rating_tasks_avg")
    private Float ratingTasksAvg;

    @Column(name = "validated", nullable = false)
    private Boolean validated = false;

    @Column(name = "proposed_by")
    private String proposedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "key_points", columnDefinition = "TEXT[]")
    private String[] keyPoints;
}