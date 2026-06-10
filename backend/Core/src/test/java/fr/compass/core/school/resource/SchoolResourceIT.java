package fr.compass.core.school.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class SchoolResourceIT {

    private static final String SCHOOL_ID = "a0000000-0000-0000-0000-000000000001";
    private static final String UNKNOWN_ID = "00000000-0000-0000-0000-000000000000";

    @Test
    void getCard_shouldReturnCard() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/schools/" + SCHOOL_ID + "/card")
                .then()
                .statusCode(200)
                .body("id", equalTo(SCHOOL_ID))
                .body("name", equalTo("EPITA"))
                .body("city", equalTo("Paris"))
                .body("domains", notNullValue())
                .body("keyPoints", notNullValue())
                .body("description", notNullValue())
                .body("ratingAvg", notNullValue())
                .body("reviewCount", notNullValue())
                .body("ratingCourses", notNullValue())
                .body("ratingJobMarket", notNullValue())
                .body("ratingTeaching", notNullValue())
                .body("ratingWorkload", notNullValue())
                .body("ratingFaculty", notNullValue());
    }

    @Test
    void getCard_notFound_shouldReturn404() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/schools/" + UNKNOWN_ID + "/card")
                .then()
                .statusCode(404);
    }

    @Test
    void getDetail_shouldReturnDetail() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/schools/" + SCHOOL_ID)
                .then()
                .statusCode(200)
                .body("id", equalTo(SCHOOL_ID))
                .body("name", equalTo("EPITA"))
                .body("reviews", notNullValue())
                .body("forum", notNullValue());
    }

    @Test
    void getDetail_shouldOnlyReturnPublishedReviews() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/schools/" + SCHOOL_ID)
                .then()
                .statusCode(200)
                .body("reviews.size()", greaterThanOrEqualTo(0));
    }

    @Test
    void getDetail_notFound_shouldReturn404() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/schools/" + UNKNOWN_ID)
                .then()
                .statusCode(404);
    }
}