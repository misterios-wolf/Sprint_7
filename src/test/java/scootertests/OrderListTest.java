package scootertests;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.notNullValue;

public class OrderListTest {

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
    }

    @DisplayName("Получение списка заказов")
    @Description("Проверка получения списка заказов и данных ответа сервера")
    @Test
    public void getOrdersList() {
        sendGetOrdersRequest();
    }

    @Step("Получить список заказов и проверить ответ сервера")
    public void sendGetOrdersRequest() {
        Response response = RestAssured.given()
                .when()
                .get("/api/v1/orders");

        response.then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("pageInfo", notNullValue())
                .body("availableStations", notNullValue());
    }
}
