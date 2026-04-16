package fr.compass.graph.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.neo4j.ogm.annotation.*;

@Getter
@Setter
@EqualsAndHashCode(exclude = "student")
@RelationshipEntity(type = "REVIEWED")
public class Review {
    @Id
    @GeneratedValue
    private Long id;

    @StartNode
    private Student student;

    @EndNode
    private Company company;

    private Integer rating;
    private String comment;
    private Integer year;
}