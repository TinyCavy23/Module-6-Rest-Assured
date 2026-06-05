package org.example.news;

import static org.example.news.core.TestData.*;
import com.codeborne.selenide.Condition;
import io.qameta.allure.Description;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.example.news.core.BaseTest;
import org.example.news.pages.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Selenide.*;

public class CreateThreeNewsTest extends BaseTest {

    @Test
    @Tag("smoke")
    @DisplayName("Create three different news in a row")
    @Description("Verify that a logged-in user can create 3 news posts with image in a row")
    @Severity(SeverityLevel.CRITICAL)
    void createThreeNews() {
        // 1. Вход
        HomePage homePage = new HomePage();
        homePage.clickSignIn();
        SignInPage signInPage = new SignInPage();
        signInPage.login(VALID_EMAIL, VALID_PASSWORD);
        $x("//button[contains(.,'Logout')]").shouldBe(Condition.visible);

        // 2. Переход в профиль
        ProfilePage.openProfile();

        // 3. Подготовка данных для трёх новостей
        record NewsData(String title, String description, String tags, String imageFile) {}
        List<NewsData> newsList = new ArrayList<>();
        newsList.add(new NewsData("Собачка Злющая", "Она правда злая (но обычно добрая)",
                "doge,evildoge", "evildog.jpg"));
        newsList.add(new NewsData("Ликвидирован", "Увы!",
                "frog,nature", "frog.jpg"));
        newsList.add(new NewsData("Игра в кота", "Интерактив",
                "cat,game", "game.jpg"));

        List<String> createdTitles = new ArrayList<>();

        // 4. Создаём каждую новость
        for (NewsData data : newsList) {
            sleep(1000);
            ProfilePage.clickAddNews();            // нажимаем "Добавить новости"
            CreateNewsModal modal = new CreateNewsModal();

            String uniqueTitle = data.title();
            createdTitles.add(uniqueTitle);
            sleep(1000);

            modal.fillTitle(uniqueTitle);
            sleep(1000);
            modal.fillDescription(data.description());
            sleep(1000);
            modal.fillTags(data.tags());
            sleep(1000);

            File imageFile = new File("src/test/resources/images/" + data.imageFile());
            if (!imageFile.exists()) {
                throw new RuntimeException("Файл " + data.imageFile() + " не найден");
            }
            modal.uploadImage(imageFile);
            sleep(1000);
            modal.submit();

            // Ждём закрытия модалки перед следующей итерацией
            $("form h5").shouldNotBe(Condition.visible);
            sleep(500); // маленькая пауза, чтобы интерфейс точно отрисовался
        }

        // 5. Переход на главную и проверка всех трёх
        $("a[href='/posts']").click();
        refresh();
        $$(".MuiCard-root").first().shouldBe(Condition.visible);

        for (String title : createdTitles) {
            $$(".MuiCard-root").findBy(Condition.text(title))
                    .shouldBe(Condition.visible, Duration.ofSeconds(30));
        }
    }
}