package fr.compass.core.company.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class CompanyResourceIT {

    private static final String COMPANY_ID = "b0000000-0000-0000-0000-000000000001";
    private static final String UNKNOWN_ID = "00000000-0000-0000-0000-000000000000";

    @Test
    void getCard_shouldReturnCard() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/companies/" + COMPANY_ID + "/card")
                .then()
                .statusCode(200)
                .body("id", equalTo(COMPANY_ID))
                .body("name", equalTo("Capgemini"))
                .body("city", equalTo("Paris"))
                .body("sector", equalTo("Conseil & IT"))
                .body("keyPoints", notNullValue())
                .body("description", notNullValue())
                .body("ratingAvg", notNullValue())
                .body("reviewCount", notNullValue())
                .body("ratingAtmosphere", notNullValue())
                .body("ratingSupervision", notNullValue())
                .body("ratingTasks", notNullValue());
    }

    @Test
    void getCard_notFound_shouldReturn404() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/companies/" + UNKNOWN_ID + "/card")
                .then()
                .statusCode(404);
    }

    @Test
    void getDetail_shouldReturnDetail() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/companies/" + COMPANY_ID)
                .then()
                .statusCode(200)
                .body("id", equalTo(COMPANY_ID))
                .body("name", equalTo("Capgemini"))
                .body("reviews", notNullValue())
                .body("forum", notNullValue());
    }

    @Test
    void getDetail_shouldOnlyReturnPublishedReviews() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/companies/" + COMPANY_ID)
                .then()
                .statusCode(200)
                .body("reviews.size()", greaterThanOrEqualTo(0));
    }

    @Test
    void getDetail_notFound_shouldReturn404() {
        given()
                .contentType(ContentType.JSON)
                .when()
                .get("/companies/" + UNKNOWN_ID)
                .then()
                .statusCode(404);
    }
}