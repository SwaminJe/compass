package fr.compass.graph.entity;

import lombok.Data;
import org.neo4j.ogm.annotation.GeneratedValue;
import org.neo4j.ogm.annotation.Id;
import org.neo4j.ogm.annotation.NodeEntity;

@Data
@NodeEntity
public class Company {
    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private String sector;
    private String city;
    private String country;
}