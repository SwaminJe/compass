package fr.compass.graph.dto;

import lombok.Data;

@Data
public class CompanyRequest {
    private String name;
    private String sector;
    private String city;
    private String country;
}