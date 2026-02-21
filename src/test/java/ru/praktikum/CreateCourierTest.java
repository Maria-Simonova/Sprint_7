package ru.praktikum;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.praktikum.api.CourierApi;
import ru.praktikum.models.CourierModel;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CreateCourierTest {

    private CourierApi courierApi;
    private CourierModel testCourier;
    private Integer createdCourierId;

    @Before
    public void setUp() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
        courierApi = new CourierApi();

        String uniqueLogin = "frodo_" + System.currentTimeMillis();
        testCourier = new CourierModel(uniqueLogin, "MyPrecious123", "Frodo");
    }

    @After
    public void tearDown() {
        if (createdCourierId != null) {
            courierApi.deleteCourier(createdCourierId);
        }
    }

    @Test
    @Step("Успешное создание курьера")
    public void testCreateCourierSuccess() {
        Response response = courierApi.createCourier(testCourier);

        response.then()
                .statusCode(201)
                .body("ok", is(true));

        createdCourierId = courierApi.loginCourierAndGetId(
                testCourier.getLogin(),
                testCourier.getPassword()
        );
    }

    @Test
    @Step("Нельзя создать двух одинаковых курьеров")
    public void testCantCreateSameCourierTwice() {
        Response firstResponse = courierApi.createCourier(testCourier);
        firstResponse.then().statusCode(201);

        createdCourierId = courierApi.loginCourierAndGetId(
                testCourier.getLogin(),
                testCourier.getPassword()
        );

        Response secondResponse = courierApi.createCourier(testCourier);

        secondResponse.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @Step("Создание курьера без обязательных полей")
    public void testCreateCourierMissingFields() {
        CourierModel courierWithoutPassword = new CourierModel(
                testCourier.getLogin(),
                null,
                testCourier.getFirstName()
        );

        Response response = courierApi.createCourier(courierWithoutPassword);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Step("Создание курьера с уже существующим логином")
    public void testCreateCourierWithExistingLogin() {
        Response firstResponse = courierApi.createCourier(testCourier);
        firstResponse.then().statusCode(201);

        createdCourierId = courierApi.loginCourierAndGetId(
                testCourier.getLogin(),
                testCourier.getPassword()
        );

        CourierModel anotherCourier = new CourierModel(
                testCourier.getLogin(),
                "differentPassword",
                "DifferentName"
        );

        Response secondResponse = courierApi.createCourier(anotherCourier);

        secondResponse.then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));
    }
}