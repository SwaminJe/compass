package fr.compass.core.user.resource;

import fr.compass.core.util.FirebaseTestUtil;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class ProfileResourceIT {

    private static final String TEST_UID = FirebaseTestUtil.TEST_UID;
    private static final String OTHER_UID = FirebaseTestUtil.OTHER_UID;

    // ============================================================
    // GET /profile/{uid} — visiteur
    // ============================================================

    @Test
    void getProfile_noToken_shouldReturnPublicProfile() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("uid", equalTo(TEST_UID))
                .body("schools", notNullValue())
                .body("companies", notNullValue())
                .body("reviews", notNullValue())
                .body("messages", notNullValue());
    }

    @Test
    void getProfile_noToken_shouldReturnProfilePicture() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("$", hasKey("profilePicture"));
    }

    @Test
    void getProfile_noToken_shouldReturnProfileFields() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("$", hasKey("description"))
                .body("$", hasKey("birthDate"))
                .body("$", hasKey("gender"))
                .body("$", hasKey("currentJobPosition"));
    }

    @Test
    void getProfile_noToken_shouldNotReturnStatusOnReviews() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("reviews.status", everyItem(nullValue()));
    }

    @Test
    void getProfile_noToken_shouldNotReturnPendingReviews() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("reviews.size()", lessThanOrEqualTo(5));
    }

    @Test
    void getProfile_noToken_shouldNotReturnAnonymousReviews() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("reviews.anonymous", everyItem(equalTo(false)));
    }

    // ============================================================
    // GET /profile/{uid} — propriétaire
    // ============================================================

    @Test
    void getProfile_owner_shouldReturnFullProfile() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("uid", equalTo(TEST_UID))
                .body("reviews.size()", greaterThan(0));
    }

    @Test
    void getProfile_owner_shouldReturnStatusOnReviews() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("reviews.find { it.status != null }", notNullValue());
    }

    @Test
    void getProfile_owner_shouldReturnPendingReviews() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("reviews.status", hasItem("pending"));
    }

    @Test
    void getProfile_otherUser_shouldReturnPublicProfile() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getOtherBearerToken())
                .when()
                .get("/profile/" + TEST_UID)
                .then()
                .statusCode(200)
                .body("reviews.status", everyItem(nullValue()));
    }

    // ============================================================
    // PATCH /profile/{uid}/reviews/{reviewId}
    // ============================================================

    @Test
    void toggleReviewAnonymous_owner_shouldReturn204() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .patch("/profile/" + TEST_UID + "/reviews/d0000000-0000-0000-0000-000000000001")
                .then()
                .statusCode(204);
    }

    @Test
    void toggleReviewAnonymous_wrongOwner_shouldReturn403() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getOtherBearerToken())
                .when()
                .patch("/profile/" + TEST_UID + "/reviews/d0000000-0000-0000-0000-000000000001")
                .then()
                .statusCode(403);
    }

    @Test
    void toggleReviewAnonymous_notFound_shouldReturn404() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .patch("/profile/" + TEST_UID + "/reviews/00000000-0000-0000-0000-000000000000")
                .then()
                .statusCode(404);
    }

    // ============================================================
    // DELETE /profile/{uid}/reviews/{reviewId}
    // ============================================================

    @Test
    void deleteReview_owner_shouldReturn204() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .delete("/profile/" + TEST_UID + "/reviews/d0000000-0000-0000-0000-000000000003")
                .then()
                .statusCode(204);
    }

    @Test
    void deleteReview_wrongOwner_shouldReturn403() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getOtherBearerToken())
                .when()
                .delete("/profile/" + TEST_UID + "/reviews/d0000000-0000-0000-0000-000000000001")
                .then()
                .statusCode(403);
    }

    @Test
    void deleteReview_notFound_shouldReturn404() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .delete("/profile/" + TEST_UID + "/reviews/00000000-0000-0000-0000-000000000000")
                .then()
                .statusCode(404);
    }

    // ============================================================
    // PATCH /profile/{uid}/messages/{messageId}
    // ============================================================

    @Test
    void toggleMessageAnonymous_owner_shouldReturn204() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .patch("/profile/" + TEST_UID + "/messages/a2000000-0000-0000-0000-000000000001")
                .then()
                .statusCode(204);
    }

    @Test
    void toggleMessageAnonymous_wrongOwner_shouldReturn403() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getOtherBearerToken())
                .when()
                .patch("/profile/" + TEST_UID + "/messages/a2000000-0000-0000-0000-000000000001")
                .then()
                .statusCode(403);
    }

    @Test
    void toggleMessageAnonymous_notFound_shouldReturn404() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .patch("/profile/" + TEST_UID + "/messages/00000000-0000-0000-0000-000000000000")
                .then()
                .statusCode(404);
    }

    // ============================================================
    // DELETE /profile/{uid}/messages/{messageId}
    // ============================================================

    @Test
    void deleteMessage_owner_shouldReturn204() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .delete("/profile/" + TEST_UID + "/messages/a2000000-0000-0000-0000-000000000002")
                .then()
                .statusCode(204);
    }

    @Test
    void deleteMessage_wrongOwner_shouldReturn403() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getOtherBearerToken())
                .when()
                .delete("/profile/" + TEST_UID + "/messages/a2000000-0000-0000-0000-000000000001")
                .then()
                .statusCode(403);
    }

    @Test
    void deleteMessage_notFound_shouldReturn404() {
        given()
                .contentType(ContentType.JSON)
                .header("Authorization", FirebaseTestUtil.getBearerToken())
                .when()
                .delete("/profile/" + TEST_UID + "/messages/00000000-0000-0000-0000-000000000000")
                .then()
                .statusCode(404);
    }
}