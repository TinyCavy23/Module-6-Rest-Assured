package org.example.news.backend;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.news.backend.models.LoginResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.example.news.core.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

public class AuthTest {

    // Базовый URL без дополнительного пути
    private static final String BASE_URL = "https://api.news.academy.dunice.net";

    // ---------------- РЕГИСТРАЦИЯ ---------------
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
        LoginResponse loginResponse = response.as(LoginResponse.class);

        // Проверки полей
        assertNotNull(loginResponse.user, "Объект пользователя должен существовать");
        assertEquals(uniqueEmail, loginResponse.user.email, "Email в ответе должен совпадать");
        assertNull(loginResponse.user.firstName, "firstName у нового пользователя должен быть null");
        assertNull(loginResponse.user.lastName, "lastName у нового пользователя должен быть null");
        assertNull(loginResponse.user.avatarPath, "avatarPath у нового пользователя должен быть null");
        assertNotNull(loginResponse.accessToken, "Токен доступа не должен быть пустым");
    }

    // ---------------- ЛОГИН ---------------
    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("POST /auth/login – успешный вход")
    void shouldLoginSuccessfully() {
        String requestBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", VALID_EMAIL, VALID_PASSWORD);

        Response response = RestAssured
                .given()
                .baseUri(BASE_URL)
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/auth/login");

        assertEquals(200, response.getStatusCode(), "Ожидался статус 200");

        // Десериализация
        LoginResponse loginResp = response.as(LoginResponse.class);

        assertNotNull(loginResp.accessToken, "Токен не должен быть пустым");
        assertEquals(VALID_EMAIL, loginResp.user.email, "Email в ответе должен совпадать с переданным");

        // ID в консоль, чтобы убедиться
        System.out.println("User ID: " + loginResp.user.id);
        assertTrue(loginResp.user.id > 0, "ID пользователя должен быть положительным");
    }

    // ---------------- ПОЛУЧЕНИЕ ИНФ О ЮЗЕРЕ ---------------
    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("GET /users/{id} – получить данные пользователя")
    void shouldGetUserById() {
        // 1. Логинимся и получаем токен + ID
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", VALID_EMAIL, VALID_PASSWORD);
        LoginResponse loginResp = RestAssured
                .given().baseUri(BASE_URL).contentType("application/json").body(loginBody)
                .when().post("/auth/login")
                .as(LoginResponse.class);
        String token = loginResp.accessToken;
        int userId = loginResp.user.id;

        // 2. Запрашиваем пользователя по ID
        Response response = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/users/" + userId);

        assertEquals(200, response.getStatusCode(), "Статус должен быть 200");
        assertEquals(VALID_EMAIL, response.jsonPath().getString("email"), "Email должен совпадать");
        assertNotNull(response.jsonPath().get("firstName"), "firstName не должен отсутствовать в ответе");
    }

    // ---------------- ИЗМЕНЕНИЕ ИНФ О ЮЗЕРЕ ---------------
    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("PATCH /users/{id} – изменить имя и фамилию")
    void shouldPatchUser() {
        // 1. Логинимся и получаем токен + ID
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", VALID_EMAIL, VALID_PASSWORD);
        LoginResponse loginResp = RestAssured
                .given().baseUri(BASE_URL).contentType("application/json").body(loginBody)
                .when().post("/auth/login")
                .as(LoginResponse.class);
        String token = loginResp.accessToken;
        int userId = loginResp.user.id;

        // 2. Отправляем PATCH-запрос (только изменяемые поля)
        String patchBody = "{\"firstName\":\"Artem\",\"lastName\":\"QA\"}";
        Response patchResponse = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .contentType("application/json")
                .body(patchBody)
                .when()
                .patch("/users/" + userId);

        assertEquals(200, patchResponse.getStatusCode(), "Ожидался статус 200");

        // 3. Проверяем через GET, что изменения применились
        Response getResponse = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/users/" + userId);

        assertEquals("Artem", getResponse.jsonPath().getString("firstName"), "Имя не обновилось");
        assertEquals("QA", getResponse.jsonPath().getString("lastName"), "Фамилия не обновилась");
    }
}