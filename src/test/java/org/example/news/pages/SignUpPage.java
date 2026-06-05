package org.example.news.pages;

import com.codeborne.selenide.Condition;
import static com.codeborne.selenide.Selenide.$;

public class SignUpPage {
    private static final String EMAIL_INPUT = "input[type='email']"; // объявляем локаторы как поля класса до тестовых методов (по POM)
    private static final String PASSWORD_INPUT = "input[type='password']";
    private static final String SUBMIT_BUTTON = "button[type='submit']";

    public void register(String email, String password) { // ПЕРЕДАЕМ В МЕТОД VALID_EMAIL И VALID_PASSWORD
        $(EMAIL_INPUT).shouldBe(Condition.visible).setValue(email);
        $(PASSWORD_INPUT).shouldBe(Condition.visible).setValue(password);
        // Ждём, пока кнопка станет активной, затем клик
        $(SUBMIT_BUTTON).shouldBe(Condition.enabled).click();
    }
}
