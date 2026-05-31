package fr.compass.graph.resource;

import fr.compass.graph.dto.SearchResponse;
import fr.compass.graph.entity.SearchType;
import fr.compass.graph.service.SearchService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.restassured.RestAssured.given;
import static org.mockito.Mockito.*;

@QuarkusTest
class SearchResourceTest {

    @InjectMock
    private SearchService searchService;

    @Test
    void searchReturns200() {
        String name = "compass";
        SearchType type = SearchType.COMPANY;
        List<SearchResponse> response = List.of(new SearchResponse());
        when(searchService.search(name, type)).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .queryParam("name", name)
                .queryParam("type", type.name())
                .when()
                .get("/search")
                .then()
                .statusCode(200);

        verify(searchService).search(name, type);
    }

    @Test
    void searchWithoutTypeFallbackToAll() {
        String name = "compass";
        List<SearchResponse> response = List.of(new SearchResponse());
        when(searchService.search(name, SearchType.ALL)).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .queryParam("name", name)
                .when()
                .get("/search")
                .then()
                .statusCode(200);

        verify(searchService).search(name, SearchType.ALL);
    }
}