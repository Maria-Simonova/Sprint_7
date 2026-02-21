package ru.praktikum;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ru.praktikum.api.OrderApi;
import ru.praktikum.models.OrderModel;
import static org.hamcrest.Matchers.notNullValue;

import java.util.Arrays;

@RunWith(Parameterized.class)
public class CreateOrderTest {

    private static OrderApi orderApi;
    private String[] colors;

    public CreateOrderTest(String[] colors) {
        this.colors = colors;
    }

    @BeforeClass
    public static void setup() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
        orderApi = new OrderApi();
    }

    @Parameterized.Parameters(name = "Тест с цветами: {0}")
    public static Iterable<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {new String[]{"BLACK"}},
                {new String[]{"GREY"}},
                {new String[]{"BLACK", "GREY"}},
                {new String[]{}},
        });
    }

    @Test
    public void testCreateOrderWithColors() {
        OrderModel order = new OrderModel(
                "Frodo",
                "Baggins",
                "The Shire, Bag End, Hobbiton",
                2,
                "+7 950 219 00 00",
                5,
                "2020-05-08",
                "Leave the ring at the door, but handle with care",
                colors
        );

        Response response = orderApi.createOrder(order);

        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }
}