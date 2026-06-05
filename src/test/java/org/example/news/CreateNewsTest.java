package org.example.news;

import static org.example.news.core.TestData.*;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import org.example.news.core.BaseTest;
import org.example.news.pages.*;
import org.junit.jupiter.api.*;
import io.qameta.allure.*;
import org.openqa.selenium.By;

import java.io.File;
import java.time.Duration;

import static com.codeborne.selenide.Selenide.*;

@Epic("News Management")
@Feature("Create News Post")
public class CreateNewsTest extends BaseTest {

    @Test
    @Tag("smoke")
    @Tag("positive")
    @DisplayName("Create a news post with image")
    @Description("Verify that a logged-in user can create a news post with image")
    @Severity(SeverityLevel.CRITICAL)
    void shouldCreateNews() {
        // Предусловие: вход
        HomePage homePage = new HomePage();
        homePage.clickSignIn();
        SignInPage signInPage = new SignInPage();
        signInPage.login(VALID_EMAIL, VALID_PASSWORD);
        sleep(2000);
        $("form h5").shouldNotBe(Condition.visible);
        $(By.xpath("//button[contains(.,'Logout')]")).shouldBe(Condition.visible);

        // 1. Переходим в профиль
        ProfilePage.openProfile();

        // 2. Нажимаем "Добавить новости"
        ProfilePage.clickAddNews();

        // 3. Заполняем форму
        CreateNewsModal modal = new CreateNewsModal();
        String newsTitle = "Собачка Злющая"; // + System.currentTimeMillis(); // уникальный заголовок
        modal.fillTitle(newsTitle);
        sleep(1000);
        modal.fillDescription("Она правда злая (но обычно добрая)");
        sleep(1000);
        modal.fillTags("doge,evildoge");
        sleep(1000);

        // 4. Загружаем нашу картинку из ресурсов
        File imageFile = new File("src/test/resources/images/evildog.jpg");
        if (!imageFile.exists()) {
            var url = getClass().getClassLoader().getResource("images/evildog.jpg");
            if (url != null) {
                imageFile = new File(url.getFile());
            } else {
                throw new RuntimeException("Файл evildog.jpg не найден ни в src/test/resources/images, ни в classpath");
            }
        }
        System.out.println("Размер файла: " + imageFile.length() + " байт");
        modal.uploadImage(imageFile);
        modal.submit();

        $("form h5").shouldNotBe(Condition.visible); // модалка закрылась

        sleep(2000);

        // Переходим на главную
        $("a[href='/posts']").click();
        Selenide.refresh();

        // Ждём новость
        $$(".MuiCard-root").findBy(Condition.text(newsTitle))
                .shouldBe(Condition.visible, Duration.ofSeconds(30));
    }
}
