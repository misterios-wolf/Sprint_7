package scootertests;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class CourierCreateTest {

    private String login = "testLogin_2";
    private String password = "testPassword";
    private String firstName = "Кирилл";
    private int courierId;
    private boolean courierCreated;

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
                .statusCode(201)
                .body("ok", equalTo(true));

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

        courierCreated = true;
    }

    @Test
    public void createCourierWithDuplicateLogin() {
        // Создаём первого курьера
        String json = "{\"login\": \"" + login + "\", \"password\": \"" + password + "\", \"firstName\": \"" + firstName + "\"}";

        given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier")
                .then()
                .statusCode(201);

        // Авторизуем первого курьера и получаем его id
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

        courierCreated = true;

        // Пытаемся создать второго курьера с тем же логином
        given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier")
                .then()
                .statusCode(409);
    }

    @Test
    public void createCourierWithoutLogin() {
        // Пытаемся создать курьера без обязательного поля login
        String json = "{\"password\": \"" + password + "\", \"firstName\": \"" + firstName + "\"}";

        given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier")
                .then()
                .statusCode(400);
    }

    @Test
    public void createCourierWithoutPassword() {
        // Пытаемся создать курьера без обязательного поля password
        String json = "{\"login\": \"" + login + "\", \"firstName\": \"" + firstName + "\"}";

        given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier")
                .then()
                .statusCode(400);
    }

    @AfterEach
    public void deleteCourier() {
        if (courierCreated) {
            given()
                    .when()
                    .delete("https://qa-scooter.education-services.ru/api/v1/courier/" + courierId)
                    .then()
                    .statusCode(200);
        }
    }
}
