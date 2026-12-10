package scootertests;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.notNullValue;

public class OrderCreateTest {

    private int track;
    private boolean orderCreated;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.education-services.ru";
    }

    private static Stream<Arguments> orderData() {
        return Stream.of(
                Arguments.of(new File("src/test/resources/orderBlack.json")),
                Arguments.of(new File("src/test/resources/orderGrey.json")),
                Arguments.of(new File("src/test/resources/orderBothColors.json")),
                Arguments.of(new File("src/test/resources/orderWithoutColor.json"))
        );
    }

    @DisplayName("Создание заказа")
    @Description("Проверка создания заказа с разными вариантами цветов")
    @ParameterizedTest
    @MethodSource("orderData")
    public void createOrder(File json) {
        sendOrderRequest(json);
    }

    @Step("Создать заказ и проверить ответ сервера")
    public void sendOrderRequest(File json) {
        Response response = RestAssured.given()
                .header("Content-type", "application/json")
                .body(json)
                .when()
                .post("/api/v1/orders");

        response.then()
                .statusCode(201)
                .and()
                .body("track", notNullValue());

        track = response.path("track");
        orderCreated = true;
    }

    @AfterEach
    @Step("Отменить созданный заказ")
    public void cancelOrder() {
        if (orderCreated) {
            Response response = RestAssured.given()
                    .header("Content-type", "application/json")
                    .body("{\"track\":" + track + "}")
                    .when()
                    .put("/api/v1/orders/cancel");

            System.out.println("Номер заказа: " + track);
            System.out.println("Статус отмены: " + response.getStatusCode());
            System.out.println("Ответ сервера: " + response.getBody().asString());
        }
    }
}
