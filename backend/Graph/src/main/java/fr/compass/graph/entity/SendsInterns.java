package fr.compass.graph.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import org.neo4j.ogm.annotation.*;

@Data
@RelationshipEntity(type = "SENDS_INTERNS")
public class SendsInterns {
    @Id
    @GeneratedValue
    private Long id;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @StartNode
    private School school;

    @EndNode
    private Company company;

    private Integer weight;
}
