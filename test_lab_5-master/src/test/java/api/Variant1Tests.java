package api;

import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

public class Variant1Tests {

    String BASE = "https://restful-booker.herokuapp.com";
    String token; // переменная для хранения токена

    @Test(priority = 1)
    void testGetAllBookings() {
        given()
                .baseUri(BASE)
                .when()
                .get("/booking")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0)); // проверка, что список не пустой
    }

    @Test(priority = 2)
    void testGetBookingById() {
        // Сначала получаем список бронирований и извлекаем первый ID
        int firstBookingId =
                given()
                        .baseUri(BASE)
                        .when()
                        .get("/booking")
                        .then()
                        .statusCode(200)
                        .extract().path("[0].bookingid"); // получаем ID первого бронирования

        // Затем получаем конкретное бронирование по ID
        given()
                .baseUri(BASE)
                .when()
                .get("/booking/" + firstBookingId)
                .then()
                .statusCode(200)
                .body("firstname", notNullValue()) // проверяем наличие firstname
                .body("firstname", is(not(emptyString()))); // проверяем, что firstname не пустой
    }

    @Test(priority = 3)
    void testCreateToken() {
        token =
                given()
                        .baseUri(BASE)
                        .contentType(ContentType.JSON)
                        .body("""
                                {
                                    "username": "admin",
                                    "password": "password123"
                                }
                                """)
                        .when()
                        .post("/auth")
                        .then()
                        .statusCode(200)
                        .body("token", notNullValue()) // проверяем, что токен получен
                        .extract().path("token"); // извлекаем токен


        System.out.println("Сгенерированный токен: " + token);

        // Здесь можно сохранить токен в системную переменную
        System.setProperty("token", token);
    }
}