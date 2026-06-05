package org.example.news.pages;

import com.codeborne.selenide.*;
import com.codeborne.selenide.WebDriverRunner;
import org.openqa.selenium.Keys;
import org.openqa.selenium.interactions.Actions;
import java.io.File;
import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;

public class EditProfilePage {

    private static final String FIRST_NAME_INPUT = "input[placeholder='Имя']";
    private static final String LAST_NAME_INPUT = "input[placeholder='Фамилия']";
    private static final String EMAIL_INPUT = "input[placeholder='Почта']";
    private static final String PASSWORD_INPUT = "input[placeholder='Пароль']";
    private static final String SUBMIT_BUTTON = "button[type='submit']";
    private static final String FILE_INPUT = "input[type='file']";

    public void setFirstName(String firstName) {
        clearAndType($(FIRST_NAME_INPUT), firstName);
    }

    public void setLastName(String lastName) {
        clearAndType($(LAST_NAME_INPUT), lastName);
    }

    public void setEmail(String email) {
        clearAndType($(EMAIL_INPUT), email);
    }

    public void setPassword(String password) {
        // Пароль вводим посимвольно для надёжности
        clearAndType($(PASSWORD_INPUT), password);
    }

    public void uploadPhoto(File imageFile) {
        Selenide.executeJavaScript("arguments[0].style.display = 'block';", $(FILE_INPUT));
        $(FILE_INPUT).sendKeys(imageFile.getAbsolutePath());
        Selenide.executeJavaScript("arguments[0].style.display = null;", $(FILE_INPUT));
        Selenide.executeJavaScript(
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                $(FILE_INPUT)
        );
        $(SUBMIT_BUTTON).shouldBe(Condition.enabled, Duration.ofSeconds(10));
    }

    public void saveChanges() {
        $(SUBMIT_BUTTON).shouldBe(Condition.enabled).click();
        // Ждём перезагрузки страницы (поле Имя должно снова появиться)
        $(FIRST_NAME_INPUT).shouldBe(Condition.visible, Duration.ofSeconds(15));
    }

    // ПРОВЕРКА ПО ИМЕНИ
    public void shouldHaveFirstName(String expectedFirstName) {
        $(FIRST_NAME_INPUT).shouldHave(Condition.value(expectedFirstName));
    }
    // ПРОВЕРКА ПО ФАМИЛИИ
    public void shouldHaveLastName(String expectedLastName) {
        $(LAST_NAME_INPUT).shouldHave(Condition.value(expectedLastName));
    }
    // ПРОВЕРКА ПО EMAIL
    public void shouldHaveEmail(String expectedEmail) {
        $(EMAIL_INPUT).shouldHave(Condition.value(expectedEmail));
    }

    // ---------- универсальная очистка + посимвольный ввод через Actions ----------
    private void clearAndType(SelenideElement element, String text) {
        element.shouldBe(Condition.visible).click();   // клик для фокуса
        Selenide.sleep(200);

        Actions actions = new Actions(WebDriverRunner.getWebDriver());
        String os = System.getProperty("os.name").toLowerCase();
        Keys modifier = os.contains("mac") ? Keys.COMMAND : Keys.CONTROL;

        // Выделить всё
        actions.keyDown(modifier).sendKeys("a").keyUp(modifier).perform();
        Selenide.sleep(150);
        // Удалить выделенное
        actions.sendKeys(Keys.DELETE).perform();
        Selenide.sleep(200);

        // Ввести текст посимвольно, чтобы React обрабатывал каждое нажатие
        for (char c : text.toCharArray()) {
            actions.sendKeys(String.valueOf(c)).perform();
            Selenide.sleep(30);   // 30 мс между символами
        }
        Selenide.sleep(100);       // завершающая пауза
    }
}