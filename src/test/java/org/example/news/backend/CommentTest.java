package org.example.news.backend;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.news.backend.models.CommentResponse;
import org.example.news.backend.models.LoginResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.example.news.core.TestData.*;
import static org.junit.jupiter.api.Assertions.*;

public class CommentTest {

    // Базовый URL без дополнительного пути
    private static final String BASE_URL = "https://api.news.academy.dunice.net";

// ---------- методы получения токена, создания новости и комментария (для тестов зменения и удаления) ----------

    private String getToken() {
        String body = String.format("{\"email\":\"%s\",\"password\":\"%s\"}", VALID_EMAIL, VALID_PASSWORD);
        Response resp = RestAssured.given().baseUri(BASE_URL).contentType("application/json").body(body)
                .when().post("/auth/login");
        assertEquals(200, resp.getStatusCode());
        return resp.as(LoginResponse.class).accessToken; // Jackson заполняет модель - tbp поле accessToken
    }

    private int createPost(String token, String title) {
        File imageFile = new File("src/test/resources/images/evildog.jpg");
        if (!imageFile.exists()) {
            var url = getClass().getClassLoader().getResource("images/evildog.jpg");
            if (url != null) imageFile = new File(url.getFile());
            else throw new RuntimeException("evildog.jpg не найден");
        }
        Response resp = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .multiPart("title", title)
                .multiPart("text", "Post for comment test")
                .multiPart("file", imageFile, "image/jpeg")
                .multiPart("tags[]", "test")
                .when().post("/posts");
        assertEquals(201, resp.getStatusCode());
        return resp.jsonPath().getInt("id");
    }

    private int createComment(String token, int postId, String text) {
        String body = String.format("{\"text\":\"%s\",\"postId\":%d}", text, postId);
        Response resp = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .contentType("application/json")
                .body(body)
                .when().post("/comments");
        assertEquals(201, resp.getStatusCode());
        return resp.jsonPath().getInt("id");
    }

    // ---------- Сами тесты ----------

    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("POST /comments – добавить комментарий к новости")
    void shouldAddComment() {
        String token = getToken();
        int postId = createPost(token, "Post for comment " + System.currentTimeMillis());

        String commentText = "Test comment " + System.currentTimeMillis();
        String body = String.format("{\"text\":\"%s\",\"postId\":%d}", commentText, postId);
        Response resp = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .contentType("application/json")
                .body(body)
                .when().post("/comments");

        assertEquals(201, resp.getStatusCode());
        CommentResponse comment = resp.as(CommentResponse.class);
        assertEquals(commentText, comment.text);
        assertEquals(postId, comment.postId);
        assertNotNull(comment.author);
    }

    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("PATCH /comments/{id} – изменить комментарий")
    void shouldUpdateComment() {
        String token = getToken();
        int postId = createPost(token, "Post for update comment " + System.currentTimeMillis());
        int commentId = createComment(token, postId, "Original text");

        String newText = "Updated comment text " + System.currentTimeMillis();
        String body = String.format("{\"text\":\"%s\"}", newText);
        Response resp = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .contentType("application/json")
                .body(body)
                .when().patch("/comments/" + commentId);

        assertEquals(200, resp.getStatusCode());
        CommentResponse updated = resp.as(CommentResponse.class);
        assertEquals(newText, updated.text);
        assertEquals(commentId, updated.id);
    }

    @Test
    @Tag("api")
    @Tag("positive")
    @DisplayName("DELETE /comments/{id} – удалить комментарий")
    void shouldDeleteComment() {
        String token = getToken();
        int postId = createPost(token, "Post for delete comment " + System.currentTimeMillis());
        int commentId = createComment(token, postId, "Comment to delete");

        Response resp = RestAssured.given()
                .baseUri(BASE_URL)
                .header("Authorization", "Bearer " + token)
                .cookie("authorization", token)
                .when().delete("/comments/" + commentId);

        assertEquals(200, resp.getStatusCode()); // согласно Swagger
    }
}
