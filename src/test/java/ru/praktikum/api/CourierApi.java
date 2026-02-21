package ru.praktikum.api;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import ru.praktikum.models.CourierModel;

public class CourierApi {

    @Step("Создание курьера")
    public Response createCourier(CourierModel courier) {
        return RestAssured.given()
                .contentType("application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Логин курьера (возвращает Response)")
    public Response loginCourier(CourierModel courier) {
        return RestAssured.given()
                .contentType("application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier/login");
    }

    @Step("Логин курьера и получение ID")
    public Integer loginCourierAndGetId(String login, String password) {
        return RestAssured.given()
                .contentType("application/json")
                .body("{\"login\":\"" + login + "\", \"password\":\"" + password + "\"}")
                .when()
                .post("/api/v1/courier/login")
                .then()
                .statusCode(200)
                .extract()
                .path("id");
    }

    @Step("Удаление курьера")
    public Response deleteCourier(int courierId) {
        return RestAssured
                .when()
                .delete("/api/v1/courier/" + courierId);
    }
}