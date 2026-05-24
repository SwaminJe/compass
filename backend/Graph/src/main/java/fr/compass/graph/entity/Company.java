package fr.compass.graph.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.neo4j.ogm.annotation.GeneratedValue;
import org.neo4j.ogm.annotation.Id;
import org.neo4j.ogm.annotation.NodeEntity;
import org.neo4j.ogm.annotation.Relationship;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@NodeEntity
public class Company {
    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private Float ratingAvg;
    private Integer reviewCount;

    @Relationship(type = "SENDS_INTERNS", direction = Relationship.Direction.INCOMING)
    private List<SendsInterns> sendsInterns = new ArrayList<>();
}