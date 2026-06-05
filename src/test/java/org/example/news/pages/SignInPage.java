package org.example.news.pages;

import com.codeborne.selenide.Condition;
import static com.codeborne.selenide.Selenide.$;

public class SignInPage {
private static final String EMAIL_INPUT = "input[type='email']"; // объявляем локаторы как поля класса до тестовых методов (по POM)
private static final String PASSWORD_INPUT = "input[type='password']";
private static final String SUBMIT_BUTTON = "button[type='submit']";

    public void login(String email, String password) {
        $(EMAIL_INPUT).shouldBe(Condition.visible).setValue(email);
        $(PASSWORD_INPUT).shouldBe(Condition.visible).setValue(password);
        // Ждём, пока кнопка станет активной, затем клик
        $(SUBMIT_BUTTON).shouldBe(Condition.enabled).click();
    }
}
