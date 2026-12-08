package scootertests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.hamcrest.Matchers.notNullValue;

public class OrderCreateTest {

    private File json = new File("src/test/resources/orderBlack.json");
    private File jsonGrey = new File("src/test/resources/orderGrey.json");
    private File jsonBothColors = new File("src/test/resources/orderBothColors.json");
    private File jsonWithoutColor = new File("src/test/resources/orderWithoutColor.json");

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
    }

    @Test
    public void createOrderWithBlackColor() {
        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("/api/v1/orders");

        response.then()
                .statusCode(201)
                .and()
                .body("track", notNullValue());
    }

    @Test
    public void createOrderWithGreyColor() {
        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body(jsonGrey)
                .when()
                .post("/api/v1/orders");

        response.then()
                .statusCode(201)
                .and()
                .body("track", notNullValue());
    }

    @Test
    public void createOrderWithBothColors() {
        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body(jsonBothColors)
                .when()
                .post("/api/v1/orders");

        response.then()
                .statusCode(201)
                .and()
                .body("track", notNullValue());
    }

    @Test
    public void createOrderWithoutColor() {
        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body(jsonWithoutColor)
                .when()
                .post("/api/v1/orders");

        response.then()
                .statusCode(201)
                .and()
                .body("track", notNullValue());
    }
}
