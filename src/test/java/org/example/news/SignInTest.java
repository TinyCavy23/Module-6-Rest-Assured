package org.example.news;

import static org.example.news.core.TestData.*;
import static com.codeborne.selenide.Selenide.sleep;
import org.example.news.core.BaseTest;
import org.example.news.pages.HomePage;
import org.example.news.pages.SignInPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static com.codeborne.selenide.Selenide.$;

@Epic("Authentification")
@Feature("login")
public class SignInTest extends BaseTest {

    private static final Logger log = LoggerFactory.getLogger(SignInTest.class);

    @Test
    @Tag("smoke")
    @Tag("positive")
    @DisplayName("Successful login")
    @Description("Verify that a user can log in with their IBS credentials and is redirected to the main page")
    @Severity(SeverityLevel.CRITICAL)
    void shouldLogInSuccessfully() {
        // Используем данные Dunice-аккаунта
        String email = VALID_EMAIL;
        String password = VALID_PASSWORD;

        // Открываем форму входа через главную страницу
        HomePage homePage = new HomePage();
        homePage.clickSignIn();
        // Выполняем вход
        SignInPage signInPage = new SignInPage();
        signInPage.login(email, password); // вызываем метод login() из класса LoginPage, передаем наши email и password для автоввода

        // Дадим странице обновиться (можно заменить на более умное ожидание позже)
        sleep(2000); // 2 секунды

        // Проверки после входа
        SoftAssertions softly = new SoftAssertions();

        // 1. Модальное окно закрылось – форма Sign In больше не видна
        softly.assertThat($("#r4t").exists())
                        .as("Модальное окно входа должно закрыться")
                        .isFalse();
        // 2. Кнопка Logout появилась в хедере
        softly.assertThat($(By.xpath("//button[contains(.,'Logout')]")).isDisplayed())
                .as("Кнопка Logout должна появиться после успешного входа")
                .isTrue();

        // 3. Заголовок "DUDSDAY" (логотип) появился
        softly.assertThat($(By.xpath("//a[text()='DUDESDAY']")).exists())
                .as("Ссылка-логотип DUDESDAY должна присутствовать на странице после входа")
                .isTrue();

        softly.assertAll();
    }
}
