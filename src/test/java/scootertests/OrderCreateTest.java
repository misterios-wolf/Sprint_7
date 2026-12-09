package scootertests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.File;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.notNullValue;

public class OrderCreateTest {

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

    @ParameterizedTest
    @MethodSource("orderData")
    public void createOrder(File json) {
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
}
