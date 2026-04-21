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
    private SchoolGraph school;

    @EndNode
    private CompanyGraph company;

    private Integer weight;
}
