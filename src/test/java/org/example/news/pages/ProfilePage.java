package org.example.news.pages;

import com.codeborne.selenide.Condition;
import org.openqa.selenium.By;
import static com.codeborne.selenide.Selenide.$;

public class ProfilePage {

    // Переход в профиль
    public static void openProfile() {
        $("a[href*='/users/']").shouldBe(Condition.visible).click();
        // Ждём появления контента профиля (например, картинка профиля)
        $("img.MuiCardMedia-img").shouldBe(Condition.visible);
    }

    // Нажатие кнопки "Добавить новости" на странице профиля
    public static void clickAddNews() {
        $(By.xpath("//button[contains(.,'Добавить новость')]"))
                .shouldBe(Condition.visible)
                .click();
        // Ждём появления модального окна
        $("form h5").shouldHave(Condition.text("Добавить новость"));
    }
}
