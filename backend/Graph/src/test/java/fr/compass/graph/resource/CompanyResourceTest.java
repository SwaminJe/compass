package fr.compass.graph.resource;

import fr.compass.graph.dto.CompanyRequest;
import fr.compass.graph.dto.CompanyResponse;
import fr.compass.graph.service.CompanyService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.mockito.Mockito.*;

@QuarkusTest
class CompanyResourceTest {

    @InjectMock
    private CompanyService companyService;

    @Test
    void createReturns201() {
        String header = "Bearer token";
        CompanyRequest request = new CompanyRequest();
        CompanyResponse response = new CompanyResponse();
        when(companyService.create(eq(header), any(CompanyRequest.class))).thenReturn(response);

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/companies")
                .then()
                .statusCode(201);

        verify(companyService).create(eq(header), any(CompanyRequest.class));
    }

    @Test
    void findAllReturns200() {
        Collection<CompanyResponse> response = List.of(new CompanyResponse());
        when(companyService.findAll()).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/companies")
                .then()
                .statusCode(200);

        verify(companyService).findAll();
    }

    @Test
    void findByIdReturns200() {
        String id = "1";
        CompanyResponse response = new CompanyResponse();
        when(companyService.findById(id)).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/companies/" + id)
                .then()
                .statusCode(200);

        verify(companyService).findById(id);
    }

    @Test
    void updateStatsReturns200() {
        String id = "1";
        String header = "Bearer token";
        CompanyRequest request = new CompanyRequest();
        CompanyResponse response = new CompanyResponse();
        when(companyService.updateStats(eq(id), eq(header), any(CompanyRequest.class))).thenReturn(response);

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .patch("/companies/" + id + "/stats")
                .then()
                .statusCode(200);

        verify(companyService).updateStats(eq(id), eq(header), any(CompanyRequest.class));
    }

    @Test
    void createThrows401() {
        String header = "Bearer invalid";
        CompanyRequest request = new CompanyRequest();
        when(companyService.create(eq(header), any(CompanyRequest.class))).thenThrow(new WebApplicationException(401));

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/companies")
                .then()
                .statusCode(401);

        verify(companyService).create(eq(header), any(CompanyRequest.class));
    }
}