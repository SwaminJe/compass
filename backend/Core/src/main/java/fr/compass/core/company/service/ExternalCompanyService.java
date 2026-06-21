package fr.compass.core.company.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.compass.core.company.dto.ExternalCompany;
import jakarta.enterprise.context.ApplicationScoped;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ExternalCompanyService {
    private static final String BASE_URL = "https://recherche-entreprises.api.gouv.fr/search";
    private static final String USER_AGENT = "compass-app/1.0";
    private static final ObjectMapper mapper = new ObjectMapper();

    public List<ExternalCompany> search(String query) {
        try {
            String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
            String url = BASE_URL + "?q=" + encodedQuery + "&per_page=10";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .GET()
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return List.of();
            }

            JsonNode root = mapper.readTree(response.body());
            JsonNode results = root.get("results");
            if (results == null || !results.isArray()) {
                return List.of();
            }

            List<ExternalCompany> companies = new ArrayList<>();
            for (JsonNode r : results) {
                companies.add(extract(r));
            }
            return companies;
        } catch (Exception e) {
            return List.of();
        }
    }

    private ExternalCompany extract(JsonNode r) {
        JsonNode siege = r.path("siege");
        JsonNode complements = r.path("complements");
        String siren = textOrNull(r, "siren");
        String siret = textOrNull(siege, "siret");
        String name = textOrNull(r, "nom_raison_sociale");
        String acronym = textOrNull(r, "sigle");
        String naf = textOrNull(r, "activite_principale");
        String city = textOrNull(siege, "libelle_commune");
        String zipCode = textOrNull(siege, "code_postal");
        String address = textOrNull(siege, "adresse");
        String size = textOrNull(r, "categorie_entreprise");
        Boolean isPublicService = boolOrNull(complements, "est_service_public");

        if (city != null) {
            city = toTitleCase(city);
        }

        return new ExternalCompany(
                siren, siret, name, acronym, naf, city, zipCode, address, size, isPublicService
        );
    }

    private String textOrNull(JsonNode node, String field) {
        JsonNode v = node.get(field);
        if (v == null || v.isNull() || v.asText().isBlank())
            return null;
        return v.asText();
    }

    private Boolean boolOrNull(JsonNode node, String field) {
        JsonNode v = node.get(field);
        if (v == null || v.isNull())
            return null;
        return v.asBoolean();
    }

    private String toTitleCase(String s) {
        String[] words = s.toLowerCase().split(" ");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) {
                sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)).append(" ");
            }
        }
        return sb.toString().trim();
    }
}
