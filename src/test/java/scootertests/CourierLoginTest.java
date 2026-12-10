package scootertests;

import io.restassured.RestAssured;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CourierLoginTest {

    private String login = "LoginTest";
    private String password = "PasswordTest";
    private String firstName = "Кирилл";
    private int courierId;
    private boolean courierCreated;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
    }

    private void createCourier() {
        RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"" + password + "\",\"firstName\":\"" + firstName + "\"}")
                .when()
                .post("/api/v1/courier")
                .then()
                .statusCode(201);
        courierCreated = true;

        courierId = RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200)
                .extract()
                .path("id");
    }

    @Test
    public void courierCanLogin() {
        createCourier();

        RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200);
    }

    @Test
    public void courierCannotLoginWithWrongPassword() {
        createCourier();

        // Пытаемся авторизоваться с правильным логином, но неправильным паролем
        RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"wrongPassword\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .log().all()
                .statusCode(404);
    }

    @Test
    public void courierCannotLoginWithoutLogin() {
        RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(400);
    }

    @Test
    public void courierCannotLoginWithNonexistentLogin() {
        RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"UnknownLoginTest\",\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(404);
    }

    @AfterEach
    public void deleteCourier() {
        if (courierCreated) {
            RestAssured.given()
                    .header("Content-type", "application/json")
                    .when()
                    .delete("/api/v1/courier/" + courierId)
                    .then()
                    .statusCode(200);
        }
    }
}
