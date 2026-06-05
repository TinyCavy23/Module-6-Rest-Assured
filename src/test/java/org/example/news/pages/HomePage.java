package org.example.news.pages;

import com.codeborne.selenide.Condition;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class HomePage {
    private static final String NEWS_CARDS = ".MuiCard-root";
    private static final String SIGN_IN_BUTTON = "button:contains('Sign In')";
    private static final String SIGN_UP_BUTTON = "button:contains('Sign Up')";

    public void shouldBeDisplayed() {
        $$(NEWS_CARDS).first().shouldBe(Condition.visible);
            }

    public void clickSignIn() {
        $(SIGN_IN_BUTTON).shouldBe(Condition.visible).click();
        //Ждем появления формы Sign In
        $("form h5:contains('Sign In')").shouldBe(Condition.visible); // Текст может быть внутри самого элемента h5 или в любом вложенном теге
    }

    public void clickSignUp() {
        $(SIGN_UP_BUTTON).shouldBe(Condition.visible).click();
        //Ждем появления формы Sign Up
        $("form h5:contains('Sign Up')").shouldBe(Condition.visible); // Текст может быть внутри самого элемента h5 или в любом вложенном теге
    }
}
