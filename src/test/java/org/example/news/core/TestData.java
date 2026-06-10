package org.example.news.core;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.platform.engine.support.discovery.SelectorResolver;

public class TestData {
    // Данные для входа (рабочий аккаунт)
    public static final String VALID_EMAIL = "a.manufrichev@dunice.net";
    public static final String VALID_PASSWORD = "@I3se*aV";

    // Можно добавить и другие константы, например, URL бэкенда
    public static final String BACKEND_URL = "https://api.news.academy.dunice.net";
}

