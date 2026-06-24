package fr.compass.graph.resource;

import fr.compass.graph.dto.SendsInternsRequest;
import fr.compass.graph.dto.SendsInternsResponse;
import fr.compass.graph.service.SendsInternsService;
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
class SendsInternsResourceTest {

    @InjectMock
    private SendsInternsService sendsInternsService;

    @Test
    void createReturns201() {
        String header = "Bearer token";
        SendsInternsRequest request = new SendsInternsRequest();
        SendsInternsResponse response = new SendsInternsResponse();
        when(sendsInternsService.create(eq(header), any(SendsInternsRequest.class))).thenReturn(response);

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/sends-interns")
                .then()
                .statusCode(201);

        verify(sendsInternsService).create(eq(header), any(SendsInternsRequest.class));
    }

    @Test
    void findByCompanyReturns200() {
        String id = "1";
        Collection<SendsInternsResponse> response = List.of(new SendsInternsResponse());
        when(sendsInternsService.findByCompany(id)).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/sends-interns/company/" + id)
                .then()
                .statusCode(200);

        verify(sendsInternsService).findByCompany(id);
    }

    @Test
    void findBySchoolReturns200() {
        String id = "1";
        Collection<SendsInternsResponse> response = List.of(new SendsInternsResponse());
        when(sendsInternsService.findBySchool(id)).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/sends-interns/school/" + id)
                .then()
                .statusCode(200);

        verify(sendsInternsService).findBySchool(id);
    }

    @Test
    void createThrows401() {
        String header = "Bearer invalid";
        SendsInternsRequest request = new SendsInternsRequest();
        when(sendsInternsService.create(eq(header), any(SendsInternsRequest.class))).thenThrow(new WebApplicationException(401));

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/sends-interns")
                .then()
                .statusCode(401);

        verify(sendsInternsService).create(eq(header), any(SendsInternsRequest.class));
    }
}