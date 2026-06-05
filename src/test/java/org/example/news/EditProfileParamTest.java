package org.example.news;

import com.codeborne.selenide.Condition;
import io.qameta.allure.*;
import org.example.news.core.BaseTest;
import org.example.news.pages.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.File;

import static com.codeborne.selenide.Selenide.*;
import static org.example.news.core.TestData.*;

@Epic("User Profile")
@Feature("Edit Profile")
public class EditProfileParamTest extends BaseTest {

    // Хранит актуальный пароль, который будет использоваться при входе.
    // На старте равен VALID_PASSWORD, после каждой смены пароля обновляется.
    private static String currentPassword = VALID_PASSWORD;

    @ParameterizedTest(name = "[{index}] Set name={0}, lastname={1}, email={2}, password={3}, avatar={4}")
    @CsvSource(delimiter = '|', textBlock = """
        # Имя | Фамилия | Почта | Пароль | Аватар
        Мышь | Поменьше | a.manufrichev@dunice.net | @I3se*aV | frog.jpg
        Мария | Сидорова | a.manufrichev@dunice.net | M2457a753M2457a753 | donkey.jpg
        Мышь | Побольше | a.manufrichev@dunice.net | @I3se*aV | face.jpg
        """)
    @Tag("smoke")
    @Tag("parameterized")
    @DisplayName("Edit user profile with multiple data sets")
    @Description("Verify that a logged-in user can edit his credentials multiple times and revert to original")
    @Severity(SeverityLevel.CRITICAL)
    void shouldEditProfileWithDifferentData(String firstName, String lastName,
                                            String email, String password,
                                            String avatarFileName) {
        // 1. Вход с текущим паролем
        HomePage homePage = new HomePage();
        homePage.clickSignIn();
        new SignInPage().login(VALID_EMAIL, currentPassword);
        $x("//button[contains(.,'Logout')]").shouldBe(Condition.visible);

        // 2. Переход в профиль
        ProfilePage.openProfile();

        // 3. Редактирование
        EditProfilePage editPage = new EditProfilePage();

        // Загружаем фото (поля могут сброситься)
        File photoFile = new File("src/test/resources/images/" + avatarFileName);
        if (!photoFile.exists()) {
            var url = getClass().getClassLoader().getResource("images/" + avatarFileName);
            if (url != null) {
                photoFile = new File(url.getFile());
            } else {
                throw new RuntimeException("Файл " + avatarFileName + " не найден");
            }
        }
        editPage.uploadPhoto(photoFile);
        sleep(500); // даём форме переварить загрузку

        // Заполняем все поля (дублируем после загрузки, чтобы гарантировать ввод)
        editPage.setFirstName(firstName);
        editPage.setLastName(lastName);
        editPage.setEmail(email);
        editPage.setPassword(password);

        // Сохраняем
        editPage.saveChanges();

        // 4. Если пароль был изменён, запоминаем новый
        if (!password.equals(currentPassword)) {
            currentPassword = password;
            System.out.println("Пароль изменён. Новый пароль: " + currentPassword);
        }

        // 5. Проверки
        editPage.shouldHaveFirstName(firstName);
        editPage.shouldHaveLastName(lastName);
        editPage.shouldHaveEmail(email);
        // Пароль не проверяем, так как поле password после перезагрузки всегда пустое
    }
}