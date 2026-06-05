package org.example.news.core;

import java.util.logging.*;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.SelectorMode;
import com.codeborne.selenide.Selenide;
import org.example.news.pages.StartPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.chrome.ChromeOptions;
import com.codeborne.selenide.Configuration;

public abstract class BaseTest {

    protected static final String BACKEND_URL = "https://api.news.academy.dunice.net";

    @BeforeAll
    static void setUpAll() {
        // 1. Отключаем красные WARNING'и Selenium --------------------------------------------------------------------
        // Отключаем все логи Selenium, связанные с devtools и chromium
        Logger.getLogger("org.openqa.selenium.devtools").setLevel(java.util.logging.Level.OFF);
        Logger.getLogger("org.openqa.selenium.chromium").setLevel(java.util.logging.Level.OFF);

        // === 2. Перенаправляем ВСЕ логи Selenide/Selenium из System.err в System.out ===
        // Тогда они станут обычного цвета (синие/белые в IDE)
        System.setProperty("selenide.log.out", "true"); // Selenide будет писать в stdout
        System.setProperty("org.slf4j.simpleLogger.logFile", "System.out"); // slf4j тоже в stdout
        //-------------------------------------------------------------------------------------------------------------

        // Отключаем всплывающее окно "Update password?" (Chrome Password Manager)
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--disable-features=PasswordManager");
        //-------------------------------------------------------------------------------------------------------------

        // Включаем jQuery для поддержки нестандартных селекторов :contains()
        Configuration.selectorMode = SelectorMode.Sizzle;
        // Основные настройки Selenide
        Configuration.browserCapabilities = options;
        Configuration.browser = "chrome";
        Configuration.browserSize = "1920x1080";
        Configuration.timeout = 15000; // 15 секунд
        Configuration.holdBrowserOpen = true; // Не закрывать браузер после теста для отладки
        // Убираем автоматическое закрытие
    }

    @BeforeEach
    void openStartPage() {
        Selenide.open("https://news.academy.dunice.net/start");
        StartPage startPage = new StartPage();
        startPage.goToApp(BACKEND_URL);
    }

    @AfterEach
    void tearDown() {
        // Не закрываем браузер, чтобы увидеть результат
        // Selenide.closeWebDriver();
    }
}