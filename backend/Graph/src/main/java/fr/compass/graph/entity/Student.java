package fr.compass.graph.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.neo4j.ogm.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@EqualsAndHashCode(exclude = "reviews")
@NodeEntity
public class Student {
    @Id
    private String uid;

    @Relationship(type = "STUDIED_AT")
    private School school;

    @Relationship(type = "REVIEWED")
    private List<Review> reviews = new ArrayList<>();
}