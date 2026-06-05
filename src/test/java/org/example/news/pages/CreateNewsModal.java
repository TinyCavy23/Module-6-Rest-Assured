package org.example.news.pages;

import com.codeborne.selenide.*;
import com.codeborne.selenide.ex.ElementShouldNot;
import org.openqa.selenium.By;
import java.io.File;
import java.time.Duration;
import static com.codeborne.selenide.Selenide.$;
import com.codeborne.selenide.SelenideElement;
import static com.codeborne.selenide.Selenide.actions;

// ОТВЕЧАЕТ ЗА ВЗАМОЖЕЙСТВИЕ С ФОРМОЙ СОЗДАНИЯ НОВОСТИ
public class CreateNewsModal {
    private static final String TITLE_INPUT = "input[placeholder='Название']";
    private static final String DESCRIPTION_INPUT = "input[placeholder='Описание']";
    private static final String TAGS_INPUT = "input[placeholder='Теги']";
    // Поле загрузки файла ТОЛЬКО внутри модалки "Добавить новость"
    private static final String FILE_INPUT =
            "//h5[contains(text(),'Добавить новость')]/ancestor::form//input[@type='file']";
    // Кнопка "Отправить" ТОЛЬКО внутри модалки
    private static final String SUBMIT_BUTTON =
            "//h5[contains(text(),'Добавить новость')]/ancestor::form//button[@type='submit']";

    public void fillTitle(String title) {
        $(TITLE_INPUT).shouldBe(Condition.visible).setValue(title);
    }

    public void fillDescription(String desc) {
        $(DESCRIPTION_INPUT).setValue(desc);
    }

    public void fillTags(String tags) {
        $(TAGS_INPUT).setValue(tags);
    }

    public void uploadImage(File imageFile) {
        $(By.xpath(FILE_INPUT)).uploadFile(imageFile);
        // Ждём активации кнопки "Отправить"
        $(By.xpath(SUBMIT_BUTTON)).shouldBe(Condition.enabled, Duration.ofSeconds(10));
    }

    public void submit() {
        // Снимаем фокус с поля тегов, кликнув по заголовку модального окна
        $("form h5").click();
        Selenide.sleep(300);

        // Пытаемся кликнуть по кнопке "Отправить"
        $(By.xpath(SUBMIT_BUTTON)).click();
    }
}