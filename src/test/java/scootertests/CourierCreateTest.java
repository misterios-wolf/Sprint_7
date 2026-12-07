package scootertests;

import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import org.junit.jupiter.api.AfterEach;

public class CourierCreateTest {

    private String login = "testLogin_2";
    private String password = "testPassword";
    private String firstName = "Кирилл";
    private int courierId;

    @Test
    public void createCourier() {
        // Создание курьера
        String json = "{\"login\": \"" + login + "\", \"password\": \"" + password + "\", \"firstName\": \"" + firstName + "\"}";
        given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier")
                .then()
                .statusCode(201);

        // Авторизация курьера
        String loginJson = "{\"login\": \"" + login + "\", \"password\": \"" + password + "\"}";
        courierId = given()
                .header("Content-type", "application/json")
                .body(loginJson)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier/login")
                .then()
                .statusCode(200)
                .extract()
                .body()
                .path("id");
    }
    @AfterEach
    public void deleteCourier() {
        given()
                .when()
                .delete("https://qa-scooter.education-services.ru/api/v1/courier/" + courierId)
                .then()
                .statusCode(200);
    }
}
