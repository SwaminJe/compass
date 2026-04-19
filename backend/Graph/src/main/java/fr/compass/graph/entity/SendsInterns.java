package fr.compass.graph.entity;

import lombok.Data;
import org.neo4j.ogm.annotation.*;

@Data
@RelationshipEntity(type = "SENDS_INTERNS")
public class SendsInterns {
    @Id
    @GeneratedValue
    private Long id;

    @StartNode
    private School school;

    @EndNode
    private Company company;

    private Integer weight;
}
