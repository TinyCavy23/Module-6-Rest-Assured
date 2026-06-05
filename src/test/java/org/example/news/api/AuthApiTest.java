package org.example.news.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.news.api.models.SignupResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class AuthApiTest {

    // Базовый URL без дополнительного пути
    private static final String BASE_URL = "https://api.news.academy.dunice.net";

    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("POST /auth/signup - Successful registration")
    void shouldRegisterNewUser() {
        String uniqueEmail = "api-test-" + System.currentTimeMillis() + "@example.com";
        String password = "SecurePass123";
        String requestBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", uniqueEmail, password);

        // Отправляем запрос напрямую по полному пути
        Response response = RestAssured
                .given()
                .baseUri(BASE_URL)            // https://api.news.academy.dunice.net
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/auth/signup");       // /auth/signup (без /api)

        // Проверяем статус (можно через then() или assertEquals)
        assertEquals(201, response.getStatusCode(), "Ожидался статус 201 Created");

        // Десериализация в объект
        SignupResponse signupResponse = response.as(SignupResponse.class);

        // Проверки полей
        assertNotNull(signupResponse.user, "Объект пользователя должен существовать");
        assertEquals(uniqueEmail, signupResponse.user.email, "Email в ответе должен совпадать");
        assertNull(signupResponse.user.firstName, "firstName у нового пользователя должен быть null");
        assertNull(signupResponse.user.lastName, "lastName у нового пользователя должен быть null");
        assertNull(signupResponse.user.avatarPath, "avatarPath у нового пользователя должен быть null");
        assertNotNull(signupResponse.accessToken, "Токен доступа не должен быть пустым");
    }
}