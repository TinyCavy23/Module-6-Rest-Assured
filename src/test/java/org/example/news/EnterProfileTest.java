package org.example.news;

import static org.example.news.core.TestData.*;
import com.codeborne.selenide.Condition;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.example.news.core.BaseTest;
import org.example.news.pages.HomePage;
import org.example.news.pages.SignInPage;
import org.example.news.pages.ProfilePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import static com.codeborne.selenide.Selenide.$;

public class EnterProfileTest extends BaseTest {
    @Test
    @Tag("smoke")
    @DisplayName("Enter User Profile after successful sign-in")
    @Description("Verify that a logged-in user can enter his profile")
    @Severity(SeverityLevel.CRITICAL)
    void enterProfile() {
        // 1. Вход
        HomePage homePage = new HomePage();
        homePage.clickSignIn();
        new SignInPage().login(VALID_EMAIL, VALID_PASSWORD);
        $(By.xpath("//button[contains(.,'Logout')]")).shouldBe(Condition.visible);

        // 2. Переход в профиль
        ProfilePage.openProfile();

        // 3. Проверка
        $(By.xpath("//button[contains(.,'Добавить новость')]")).shouldBe(Condition.visible);
        System.out.println("Проверка пройдена");
    }
}
