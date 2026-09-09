package fr.compass.graph.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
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
    private String id;
    private String name;
    private Float ratingAvg;
    private Integer reviewCount;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Relationship(type = "SENDS_INTERNS", direction = Relationship.Direction.INCOMING)
    private List<SendsInterns> sendsInterns = new ArrayList<>();
}