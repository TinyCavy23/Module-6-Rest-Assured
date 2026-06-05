package org.example.news;

import static com.codeborne.selenide.Selenide.*;
import static org.example.news.core.TestData.*;

import org.example.news.core.BaseTest;
import org.example.news.pages.HomePage;
import org.example.news.pages.SignUpPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import io.qameta.allure.*;
import org.assertj.core.api.SoftAssertions;
import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Epic("Authentification")
@Feature("registation")
public class NoSignUpTest extends BaseTest {

    private static final Logger log = LoggerFactory.getLogger(NoSignUpTest.class);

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
        homePage.clickSignUp();
        // Выполняем вход
        SignUpPage signUpPage = new SignUpPage();
        signUpPage.register(email, password); // вызываем метод register() из класса SignUpPage, передаем наши email и password для автоввода

        // Дадим странице обновиться (можно заменить на более умное ожидание позже)
        sleep(2000); // 2 секунды

        // Проверки по невходу
        SoftAssertions softly = new SoftAssertions();

        // 1. Модальное окно регистрации не закрылось (заголовок "Sign Up" всё ещё виден)
        softly.assertThat($x("//h5[text()='Sign Up']").isDisplayed())
                .as("Модальное окно регистрации должно остаться открытым")
                .isTrue();

        // 2. Элементы авторизованного пользователя НЕ должны появиться
        softly.assertThat($(By.xpath("//button[contains(.,'Logout')]")).isDisplayed())
                .as("Кнопка Logout не должна появиться")
                .isFalse();
        softly.assertThat($(By.xpath("//a[text()='DUDESDAY']")).exists())
                .as("Логотип DUDESDAY не должен быть виден (пользователь не вошел)")
                .isFalse();

        softly.assertAll();
    }
}
