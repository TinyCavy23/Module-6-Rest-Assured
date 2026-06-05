package org.example.news.pages;

import com.codeborne.selenide.Condition;
import static com.codeborne.selenide.Selenide.$;

public class StartPage {
    private static final String URL_INPUT = "input[type='text']";
    private static final String GO_BUTTON = "button[type='button']";

    public void goToApp(String backendUrl) {
        // Ждём, когда поле ввода появится
        $(URL_INPUT).shouldBe(Condition.visible).setValue(backendUrl);
        // Ждём, когда кнопка станет активной, и кликаем
        $(GO_BUTTON).shouldBe(Condition.enabled).click();
    }
}