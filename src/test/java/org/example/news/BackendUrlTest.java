package org.example.news;

import org.example.news.core.BaseTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Condition.*;

public class BackendUrlTest extends BaseTest {

    @Test
    @DisplayName("Проверка успешного перехода со стартовой страницы")
    void shouldProceedFromStartPage() {
        $("button:contains('Sign In')").shouldBe(visible);
    }
}
