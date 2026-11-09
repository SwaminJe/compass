package fr.compass.authentication.resource;

import fr.compass.authentication.dto.*;
import fr.compass.authentication.service.UserService;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.ws.rs.WebApplicationException;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.mockito.Mockito.*;

@QuarkusTest
class UserResourceTest {

    @InjectMock
    private UserService userService;

    @Test
    void registerReturns201() {
        RegisterRequest request = new RegisterRequest();
        UserResponse response = new UserResponse();
        when(userService.register(any(RegisterRequest.class))).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/users/register")
                .then()
                .statusCode(201);

        verify(userService).register(any(RegisterRequest.class));
    }

    @Test
    void loginReturns200() {
        LoginRequest request = new LoginRequest();
        LoginResponse response = new LoginResponse();
        when(userService.login(any(LoginRequest.class))).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/users/login")
                .then()
                .statusCode(200);

        verify(userService).login(any(LoginRequest.class));
    }

    @Test
    void anonymousReturns201() {
        LoginResponse response = new LoginResponse();
        when(userService.createAnonymous()).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .when()
                .post("/users/anonymous")
                .then()
                .statusCode(201);

        verify(userService).createAnonymous();
    }

    @Test
    void refreshReturns200() {
        RefreshRequest request = new RefreshRequest();
        LoginResponse response = new LoginResponse();
        when(userService.refresh(any(RefreshRequest.class))).thenReturn(response);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/users/refresh")
                .then()
                .statusCode(200);

        verify(userService).refresh(any(RefreshRequest.class));
    }

    @Test
    void resetPasswordReturns204() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setEmail("user@example.com");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/users/reset-password")
                .then()
                .statusCode(204);

        verify(userService).sendPasswordReset(any(ResetPasswordRequest.class));
    }

    @Test
    void convertReturns200() {
        String header = "Bearer token";
        RegisterRequest request = new RegisterRequest();
        LoginResponse response = new LoginResponse();
        when(userService.convertAnonymous(eq(header), any(RegisterRequest.class))).thenReturn(response);

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/users/convert")
                .then()
                .statusCode(200);

        verify(userService).convertAnonymous(eq(header), any(RegisterRequest.class));
    }

    @Test
    void getMeReturns200() {
        String header = "Bearer token";
        UserResponse response = new UserResponse();
        when(userService.getMe(header)).thenReturn(response);

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .when()
                .get("/users/me")
                .then()
                .statusCode(200);

        verify(userService).getMe(header);
    }

    @Test
    void getMeThrows401() {
        String header = "Bearer invalid";
        when(userService.getMe(header)).thenThrow(new WebApplicationException(401));

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .when()
                .get("/users/me")
                .then()
                .statusCode(401);

        verify(userService).getMe(header);
    }

    @Test
    void updateReturns200() {
        String header = "Bearer token";
        UpdateRequest request = new UpdateRequest();
        UserResponse response = new UserResponse();
        when(userService.update(eq(header), any(UpdateRequest.class))).thenReturn(response);

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .put("/users/me")
                .then()
                .statusCode(200);

        verify(userService).update(eq(header), any(UpdateRequest.class));
    }

    @Test
    void deleteReturns204() {
        String header = "Bearer token";
        doNothing().when(userService).delete(header);

        given()
                .header("Authorization", header)
                .contentType(ContentType.JSON)
                .when()
                .delete("/users/me")
                .then()
                .statusCode(204);

        verify(userService).delete(header);
    }
}