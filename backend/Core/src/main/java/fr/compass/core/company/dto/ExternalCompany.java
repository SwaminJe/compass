package fr.compass.core.company.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ExternalCompany (
    String siren,
    String siret,
    String name,
    String acronym,
    String sector,
    String city,
    String zipCode,
    String address,
    String size,
    Boolean isPublicService
) {}
