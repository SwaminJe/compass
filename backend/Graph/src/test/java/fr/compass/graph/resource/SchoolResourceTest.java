package fr.compass.graph.resource;

import fr.compass.graph.dto.SchoolRequest;
import fr.compass.graph.dto.SchoolResponse;
import fr.compass.graph.service.SchoolService;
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
class SchoolResourceTest {

    @InjectMock
    private SchoolService schoolService;

    @Test
    void createReturns201() {
        String header = "Bearer token";
        SchoolRequest request = new SchoolRequest();
        SchoolResponse response = new SchoolResponse();
        when(schoolService.create(eq(header), any(SchoolRequest.class))).thenReturn(response);

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/schools")
                .then()
                .statusCode(201);

        verify(schoolService).create(eq(header), any(SchoolRequest.class));
    }

    @Test
    void findAllReturns200() {
        Collection<SchoolResponse> response = List.of(new SchoolResponse());
        when(schoolService.findAll()).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/schools")
                .then()
                .statusCode(200);

        verify(schoolService).findAll();
    }

    @Test
    void findByIdReturns200() {
        String id = "1";
        SchoolResponse response = new SchoolResponse();
        when(schoolService.findById(id)).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/schools/" + id)
                .then()
                .statusCode(200);

        verify(schoolService).findById(id);
    }

    @Test
    void updateStatsReturns200() {
        String id = "1";
        String header = "Bearer token";
        SchoolRequest request = new SchoolRequest();
        SchoolResponse response = new SchoolResponse();
        when(schoolService.updateStats(eq(id), eq(header), any(SchoolRequest.class))).thenReturn(response);

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .patch("/schools/" + id + "/stats")
                .then()
                .statusCode(200);

        verify(schoolService).updateStats(eq(id), eq(header), any(SchoolRequest.class));
    }

    @Test
    void createThrows401() {
        String header = "Bearer invalid";
        SchoolRequest request = new SchoolRequest();
        when(schoolService.create(eq(header), any(SchoolRequest.class))).thenThrow(new WebApplicationException(401));

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/schools")
                .then()
                .statusCode(401);

        verify(schoolService).create(eq(header), any(SchoolRequest.class));
    }
}