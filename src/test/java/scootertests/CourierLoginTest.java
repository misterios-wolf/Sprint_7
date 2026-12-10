package scootertests;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.equalTo;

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

    @Step("Создать нового курьера и получить его ID")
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

    @Step("Авторизовать курьера")
    public Response loginCourier() {

        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login");

        return response;
    }

    @Step("Попытка авторизоваться с неправильным паролем")
    public Response loginCourierWithWrongPassword() {

        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\",\"password\":\"wrongPassword\"}")
                .when()
                .post("/api/v1/courier/login");

        return response;
    }

    @Step("Попытка авторизоваться без логина")
    public Response loginCourierWithoutLogin() {

        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login");

        return response;
    }

    @Step("Попытка авторизоваться без пароля")
    public Response loginCourierWithoutPassword() {

        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"" + login + "\"}")
                .when()
                .post("/api/v1/courier/login");

        return response;
    }

    @Step("Попытка авторизоваться с несуществующим логином")
    public Response loginCourierWithNonexistentLogin() {

        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body("{\"login\":\"UnknownLoginTest\",\"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login");

        return response;
    }

    @DisplayName("Авторизация курьера")
    @Description("Проверка успешной авторизации созданного курьера")
    @Test
    public void courierCanLogin() {
        createCourier();

        Response response = loginCourier();

        response.then()
                .statusCode(200)
                .body("id", equalTo(courierId));
    }

    @DisplayName("Авторизация с неправильным паролем")
    @Description("Проверка невозможности авторизации с неверным паролем")
    @Test
    public void courierCannotLoginWithWrongPassword() {
        Response response = loginCourierWithWrongPassword();

        response.then()
                .statusCode(404);
    }

    @DisplayName("Авторизация без логина")
    @Description("Проверка невозможности авторизации без обязательного поля login")
    @Test
    public void courierCannotLoginWithoutLogin() {
        Response response = loginCourierWithoutLogin();

        response.then()
                .statusCode(400);
    }

    @DisplayName("Авторизация без пароля")
    @Description("Проверка невозможности авторизации без обязательного поля password")
    @Test
    public void courierCannotLoginWithoutPassword() {
        Response response = loginCourierWithoutPassword();

        response.then()
                .statusCode(400);
    }

    @DisplayName("Авторизация с несуществующим логином")
    @Description("Проверка невозможности авторизации курьера, которого нет в системе")
    @Test
    public void courierCannotLoginWithNonexistentLogin() {
        Response response = loginCourierWithNonexistentLogin();

        response.then()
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
