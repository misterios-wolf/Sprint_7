package scootertests;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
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
    @DisplayName("Создание курьера")
    @Description("Проверка успешного создания нового курьера")
    public void createCourierTest() {

        // Создание курьера
        Response response = createCourier();

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));

        // Авторизация курьера
        Response loginResponse = loginCourier();

        courierId = loginResponse.then()
                .statusCode(200)
                .extract()
                .body()
                .path("id");

        courierCreated = true;
    }

    @Step("Создать нового курьера")
    public Response createCourier() {

        String json = "{\"login\": \"" + login + "\", \"password\": \"" + password + "\", \"firstName\": \"" + firstName + "\"}";

        Response response = given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier");

        return response;
    }

    @Step("Авторизовать курьера и получить его ID")
    public Response loginCourier() {

        String loginJson = "{\"login\": \"" + login + "\", \"password\": \"" + password + "\"}";

        Response response = given()
                .header("Content-type", "application/json")
                .body(loginJson)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier/login");

        return response;
    }

    @Step("Попытаться создать курьера с уже существующим логином")
    public Response tryCreateCourierWithDuplicateLogin() {

        String json = "{\"login\": \"" + login + "\", \"password\": \"" + password + "\", \"firstName\": \"" + firstName + "\"}";

        Response response = given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier");

        return response;
    }

    @Step("Попытаться создать курьера без логина")
    public Response tryCreateCourierWithoutLogin() {

        String json = "{\"password\": \"" + password + "\", \"firstName\": \"" + firstName + "\"}";

        Response response = given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier");

        return response;
    }

    @Step("Попытаться создать курьера без пароля")
    public Response tryCreateCourierWithoutPassword() {

        String json = "{\"login\": \"" + login + "\", \"firstName\": \"" + firstName + "\"}";

        Response response = given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("https://qa-scooter.education-services.ru/api/v1/courier");

        return response;
    }

    @Step("Удалить курьера")
    public void deleteCourierById(int courierId) {

        given()
                .when()
                .delete("https://qa-scooter.education-services.ru/api/v1/courier/" + courierId)
                .then()
                .statusCode(200);
    }

    @Test
    @DisplayName("Создание курьера с уже существующим логином")
    @Description("Проверка невозможности создания двух курьеров с одинаковым логином")
    public void createCourierWithDuplicateLogin() {

        // Создаём первого курьера
        Response response = createCourier();

        response.then()
                .statusCode(201)
                .body("ok", equalTo(true));

        // Авторизуем первого курьера и получаем его ID
        Response loginResponse = loginCourier();

        courierId = loginResponse.then()
                .statusCode(200)
                .extract()
                .body()
                .path("id");

        courierCreated = true;

        // Пытаемся создать второго курьера с тем же логином
        Response duplicateResponse = tryCreateCourierWithDuplicateLogin();

        duplicateResponse.then()
                .statusCode(409);
    }

    @Test
    @DisplayName("Создание курьера без логина")
    @Description("Проверка невозможности создания курьера без обязательного поля login")
    public void createCourierWithoutLogin() {

        // Пытаемся создать курьера без обязательного поля login
        Response response = tryCreateCourierWithoutLogin();

        response.then()
                .statusCode(400);
    }

    @Test
    @DisplayName("Создание курьера без пароля")
    @Description("Проверка невозможности создания курьера без обязательного поля password")
    public void createCourierWithoutPassword() {

        // Пытаемся создать курьера без обязательного поля password
        Response response = tryCreateCourierWithoutPassword();

        response.then()
                .statusCode(400);
    }

    @AfterEach
    public void deleteCourier() {

        if (courierCreated) {
            deleteCourierById(courierId);
            courierCreated = false;
        }
    }
}
