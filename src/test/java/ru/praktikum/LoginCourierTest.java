package ru.praktikum;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.*;
import ru.praktikum.api.CourierApi;
import ru.praktikum.models.CourierModel;
import static org.hamcrest.Matchers.*;

public class LoginCourierTest {

    private static CourierApi courierApi;
    private Integer courierId;
    private CourierModel testCourier;

    @BeforeClass
    public static void setup() {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
        courierApi = new CourierApi();
    }

    @Before
    public void prepareTestData() {
        String uniqueLogin = "frodo_login_" + System.currentTimeMillis();
        testCourier = new CourierModel(uniqueLogin, "Mordor123", "Frodo");

        courierApi.createCourier(testCourier);

        courierId = courierApi.loginCourierAndGetId(
                testCourier.getLogin(),
                testCourier.getPassword()
        );
    }

    @After
    public void cleanUp() {
        if (courierId != null) {
            courierApi.deleteCourier(courierId);
        }
    }

    @Test
    public void testValidLogin() {
        Response response = courierApi.loginCourier(testCourier);

        response.then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    public void testInvalidLogin() {
        CourierModel invalidCourier = new CourierModel(
                "invalid_login_" + System.currentTimeMillis(),
                "Mordor123",
                "Frodo"
        );

        Response response = courierApi.loginCourier(invalidCourier);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    public void testInvalidPassword() {
        CourierModel invalidCourier = new CourierModel(
                testCourier.getLogin(),
                "wrong_password",
                "Frodo"
        );

        Response response = courierApi.loginCourier(invalidCourier);

        response.then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    public void testLoginWithoutRequiredFields() {
        CourierModel incompleteCourier = new CourierModel(
                testCourier.getLogin(),
                "",
                "Frodo"
        );

        Response response = courierApi.loginCourier(incompleteCourier);

        response.then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }
}