package org.example.news.backend;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.news.backend.models.PostListResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.example.news.backend.models.LoginResponse;
import org.example.news.backend.models.PostResponse;

import java.io.File;
import java.util.List;

import static org.example.news.core.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

public class NewsTest {
    // Базовый URL без дополнительного пути
    private static final String BASE_URL = "https://api.news.academy.dunice.net";

    // ---------------- СОЗДАНИЕ НОВОСТИ ----------------
    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("POST /posts - создать новость (авторизованный)")
    void shouldCreateNews() {
        // 1. Получить токен (через логин)
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", VALID_EMAIL, VALID_PASSWORD);
        Response loginResp = RestAssured
                .given().baseUri(BASE_URL).contentType("application/json").body(loginBody)
                .when().post("/auth/login");
        assertEquals(200, loginResp.getStatusCode());
        LoginResponse login = loginResp.as(LoginResponse.class);
        String token = login.accessToken;
        System.out.println("Токен: " + token);


        // 2. Подготавка файла
        File imageFile = new File("src/test/resources/images/evildog.jpg");
        if (!imageFile.exists()) {
            var url = getClass().getClassLoader().getResource("images/evildog.jpg");
            if (url != null) {
                imageFile = new File(url.getFile());
            } else {
                throw new RuntimeException("Тестовое изображение не найдено");
            }
        }

        String newsTitle = "Test API News" + System.currentTimeMillis();

        // 3. Multipart - запрос
        Response createResp = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .multiPart("title", newsTitle) // заголовок
                .multiPart("text", "Content of the test news is created via api") // описание
                .multiPart("file", imageFile, "image/jpeg") // картинка
                .multiPart("tags[]", "test") // тег 1
                .multiPart("tags[]", "api") // тег 2
                .when()
                .post("/posts");

        if (createResp.getStatusCode() != 201) {
            System.out.println("Response status: " + createResp.getStatusCode());
            System.out.println("Response body: " + createResp.getBody().asString());

            assertEquals(201, createResp.getStatusCode(), "Ожидался код 201 Created");

            // 4. Десериализуем ответ и проверяем поля
            PostResponse post = createResp.as(PostResponse.class);
            assertTrue(post.id > 0, "ID новости должен быть положительным");
            assertEquals(newsTitle, post.title, "Заголовок должен совпадать");
            assertNotNull(post.author, "Автор должен быть указан");
            assertEquals(VALID_EMAIL, post.author.email, "Email автора должен совпадать");
            assertNotNull(post.tags, "Теги должны быть не null");
            assertTrue(post.tags.size() >= 1, "Должен быть хотя бы один тег");
        }
    }

    // --------------- ПОЛУЧЕНИЕ ВСЕХ НОВОСТЕЙ ---------------
    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("GET /posts – получить все новости")
    void shouldGetAllNews() {
        // 1. Логиним
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", VALID_EMAIL, VALID_PASSWORD);
        Response loginResp = RestAssured
                .given().baseUri(BASE_URL).contentType("application/json").body(loginBody)
                .when().post("/auth/login");
        assertEquals(200, loginResp.getStatusCode());
        String token = loginResp.jsonPath().getString("accessToken");

        // 2. Список новостей (?limit=5 для ускорения)
        Response response = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .queryParam("limit", 5)
                .when()
                .get("/posts");

        // 3. Проверяем статус и структуру ответа
        assertEquals(200, response.getStatusCode(), "Ожидался статус 200");
        PostListResponse listResponse = response.as(PostListResponse.class); // Десериализация в PostListResponse
        assertNotNull(listResponse.posts, "Список постов должен присутствовать");
        assertTrue(listResponse.total > 0, "Общее количество новостей должно быть > 0");
        assertFalse(listResponse.posts.isEmpty(), "Массив постов не должен быть пустым");

        // Проверим поля первого поста
        PostResponse firstPost = listResponse.posts.get(0);
        assertNotNull(firstPost.title, "Заголовок первой новости не должен быть null");
        assertNotNull(firstPost.author, "Автор первой новости не должен быть null");
    }

    // ------- ПОЛУЧЕНИЕ ОДНОЙ НОВОСТИ ----------
    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("GET /posts/{id} – получить новость по ID")
    void shouldGetPostById() {
        // 1. Логинимся и получаем токен
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", VALID_EMAIL, VALID_PASSWORD);
        Response loginResp = RestAssured
                .given().baseUri(BASE_URL).contentType("application/json").body(loginBody)
                .when().post("/auth/login");
        assertEquals(200, loginResp.getStatusCode());
        String token = loginResp.jsonPath().getString("accessToken");

        // 2. Получаем список новостей, чтобы взять ID первой
        Response listResp = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .queryParam("limit", 1)
                .when()
                .get("/posts");
        assertEquals(200, listResp.getStatusCode());
        PostListResponse list = listResp.as(PostListResponse.class);
        assertFalse(list.posts.isEmpty(), "Для теста нужна хотя бы одна новость");
        int postId = list.posts.get(0).id;

        // 3. Запрашиваем конкретную новость
        Response response = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .when()
                .get("/posts/" + postId);

        // 4. Проверки
        assertEquals(200, response.getStatusCode(), "Ожидался статус 200");
        PostResponse post = response.as(PostResponse.class);
        assertEquals(postId, post.id, "ID в ответе должен совпадать с запрошенным");
        assertNotNull(post.title, "Заголовок не должен быть пустым");
        assertNotNull(post.author, "Автор не должен быть null");
    }

    // ---------- ИЗМЕНЕНИЕ НОВОСТИ -------------
    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("PATCH /posts/{id} – обновить новость")
    void shouldUpdatePost() {
        // 1. Логинимся
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", VALID_EMAIL, VALID_PASSWORD);
        Response loginResp = RestAssured
                .given().baseUri(BASE_URL).contentType("application/json").body(loginBody)
                .when().post("/auth/login");
        assertEquals(200, loginResp.getStatusCode());
        String token = loginResp.jsonPath().getString("accessToken");

        // 2. Создаём новость, чтобы было что обновлять
        File imageFile = new File("src/test/resources/images/evildog.jpg");
        if (!imageFile.exists()) {
            var url = getClass().getClassLoader().getResource("images/evildog.jpg");
            if (url != null) imageFile = new File(url.getFile());
            else throw new RuntimeException("Тестовое изображение не найдено");
        }
        String initialTitle = "Initial Title " + System.currentTimeMillis();
        Response createResp = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .multiPart("title", initialTitle)
                .multiPart("text", "Initial text")
                .multiPart("file", imageFile, "image/jpeg")
                .multiPart("tags[]", "test")
                .when()
                .post("/posts");
        assertEquals(201, createResp.getStatusCode());
        int postId = createResp.jsonPath().getInt("id");

        // 3. Изменяем новость - заголовок и картинку
        String updatedTitle = "Updated Title " + System.currentTimeMillis();
        File newImage = new File("src/test/resources/images/frog.jpg");
        if (!newImage.exists()) newImage = imageFile; // если нет, берем ту же

        Response patchResp = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .multiPart("title", updatedTitle)
                .multiPart("text", "New text")
                .multiPart("file", newImage, "image/jpeg")
                .when()
                .patch("/posts/" + postId);

        // 4. Проверяем ответ
        assertEquals(200, patchResp.getStatusCode(), "Ожидался статус 200");
        PostResponse updatedPost = patchResp.as(PostResponse.class);
        assertEquals(updatedTitle, updatedPost.title, "Заголовок не обновился");
        assertEquals(postId, updatedPost.id, "ID должен остаться прежним");
        assertNotNull(updatedPost.coverPath, "Путь к обложке должен быть заполнен");

        // 5. GET, чтобы проверить, что изменения сохранились
        Response getResp = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .when()
                .get("/posts/" + postId);
        assertEquals(200, getResp.getStatusCode());
        PostResponse fetchedPost = getResp.as(PostResponse.class);
        assertEquals(updatedTitle, fetchedPost.title);
    }

    // ------------- УДАЛЕНИЕ НОВОСТИ ---------------
    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("DELETE /posts/{id} – удалить новость")
    void shouldDeletePost() {
        // 1. Логинимся
        String loginBody = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", VALID_EMAIL, VALID_PASSWORD);
        Response loginResp = RestAssured
                .given().baseUri(BASE_URL).contentType("application/json").body(loginBody)
                .when().post("/auth/login");
        assertEquals(200, loginResp.getStatusCode());
        String token = loginResp.jsonPath().getString("accessToken");

        // 2. Создаём новость для удаления
        File imageFile = new File("src/test/resources/images/evildog.jpg");
        if (!imageFile.exists()) {
            var url = getClass().getClassLoader().getResource("images/evildog.jpg");
            if (url != null) imageFile = new File(url.getFile());
            else throw new RuntimeException("Тестовое изображение не найдено");
        }
        String title = "To be deleted " + System.currentTimeMillis();
        Response createResp = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .multiPart("title", title)
                .multiPart("text", "This news will be deleted")
                .multiPart("file", imageFile, "image/jpeg")
                .multiPart("tags[]", "test")
                .when()
                .post("/posts");
        assertEquals(201, createResp.getStatusCode());
        int postId = createResp.jsonPath().getInt("id");

        // 3. Удаляем
        Response deleteResp = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .when()
                .delete("/posts/" + postId);

        assertEquals(200, deleteResp.getStatusCode(), "Ожидался статус 204 No Content");

        // 4. GET должен вернуть 404
        Response getResp = RestAssured
                .given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .when()
                .get("/posts/" + postId);
        assertEquals(404, getResp.getStatusCode(), "Ожидался статус 404 Not Found после удаления");
    }
}
