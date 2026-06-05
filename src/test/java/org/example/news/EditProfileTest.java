package org.example.news;

import org.example.news.pages.EditProfilePage;
import static com.codeborne.selenide.Selenide.*;
import static org.example.news.core.TestData.*;
import com.codeborne.selenide.Condition;
import io.qameta.allure.*;
import org.example.news.core.BaseTest;
import org.example.news.pages.HomePage;
import org.example.news.pages.SignInPage;
import org.example.news.pages.ProfilePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.File;

@Epic("User Profile")
@Feature("Edit Profile")
public class EditProfileTest extends BaseTest {
    @Test
    @Tag("smoke")
    @DisplayName("Edit User Profile after entering it")
    @Description("Verify that a logged-in user can edit his credentials inside the profile")
    @Severity(SeverityLevel.CRITICAL)
    void shouldEditProfile() {
        // 1. Вход
        HomePage homePage = new HomePage();
        homePage.clickSignIn();
        new SignInPage().login(VALID_EMAIL, VALID_PASSWORD);
        $x("//button[contains(.,'Logout')]").shouldBe(Condition.visible);

        // 2. Переход в профиль
        ProfilePage.openProfile();

        // 3. Редактирование
        EditProfilePage editPage = new EditProfilePage();

        String newName = "Мыш";
        String newLastName = "Побольше";
        String newEmail = "a.manufrichev@dunice.net";
        String newPassword = "@I3se*aV";

        // Загружаем фото
        File photoFile = new File("src/test/resources/images/donkey.jpg");
        if (!photoFile.exists()) {
            var url = getClass().getClassLoader().getResource("images/donkey.jpg");
            if (url != null) {
                photoFile = new File(url.getFile());
            } else {
                throw new RuntimeException("Фото donkey.jpg не найдено");
            }
        }
        sleep(500);
        editPage.uploadPhoto(photoFile);
        sleep(500);
        editPage.setFirstName(newName);
        sleep(500);
        editPage.setLastName(newLastName);
        sleep(500);
        editPage.setEmail(newEmail);
        sleep(500);
        editPage.setPassword(newPassword);
        sleep(500);
        editPage.saveChanges();
        sleep(500);

        // 4. Проверяем, что имя обновилось (значение в полях) // методы лежат в EditProfilePage
        editPage.shouldHaveFirstName(newName);
        editPage.shouldHaveLastName(newLastName);
        editPage.shouldHaveEmail(newEmail);
    }
}
