package org.example;

import java.time.Duration;
import java.util.List;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import javax.swing.*;

public class TestsUi {
    WebDriver driver;

    @Before
    public void openDriver() {
        System.setProperty("webdriver.chrome.driver", "/Users/kate/environments/chromedriver-mac-arm64/chromedriver");//открытие браузера
        driver = new ChromeDriver();
    }

    @Test
    public void strangerThingsSearchGoogle() throws InterruptedException {
        //Перейти на сайт
        driver.get("https://pikabu.ru/");//открытие браузера

        //Убедиться, что заголовок сайта: «Горячее – самые интересные и обсуждаемые посты | Пикабу».
        Assert.assertEquals(driver.getCurrentUrl(), "https://pikabu.ru/");//проверка браузера
        Assert.assertEquals(driver.getTitle(), "Горячее – самые интересные и обсуждаемые посты | Пикабу");//проверка заголовка


        // Ожидаем появления Модального окна рекламы
        try {
            WebDriverWait wait2 = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement iframe = wait2.until(ExpectedConditions.presenceOfElementLocated(// доступен
                    By.tagName("iframe") // ищем по части класса
            ));
            driver.switchTo().frame("iframe");//переключились во frame
            WebElement adCloseButton = wait2.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector("[data-testid=\"suggest:header:closer\"]") // ищем по части класса
            ));
            adCloseButton.click();
            System.out.println("Реклама закрыта");
        } catch (TimeoutException e) {
            System.out.println("Рекламное окно не появилось");
        } catch (NoSuchFrameException e) {
            System.out.println("Frame с рекламой не загрузился");
        } finally {
            // После работы с элементом вернуться
            driver.switchTo().defaultContent();
        }

        // Теперь кликаем кнопку «Войти».
        try {
            WebDriverWait waitClickableButton = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement loginButton = waitClickableButton.until(ExpectedConditions.elementToBeClickable(
                    By.cssSelector(".pkb-normal-btn.header-right-menu__login-button") // ищем кнопу
            ));
            loginButton.click();
            System.out.println("Кнопка \"Войти\" нажата");
        } catch (TimeoutException e) {
            System.out.println("Кнопка не кликабельна");
        }

        // Создаем явное ожидание
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Ожидаем появления модального окна «Авторизация»
        wait.until(ExpectedConditions.and(
                // Заголовок видно и содержит правильный текст
                ExpectedConditions.textToBe(
                        By.cssSelector("div.auth__notice"),
                        "Необходимо войти или зарегистрироваться"
                )

        ));

        // Получаем элемент Логин и вводим Qwerty
        List<WebElement> loginFields = driver.findElements(By.cssSelector("[placeholder=\"Логин\"]"));
        if (loginFields.size() > 1) {
            loginFields.get(1).sendKeys("Qwerty");
        }

        // Получаем элемент Пароль и вводим Qwerty placeholder="Пароль"
        List<WebElement> passwordFields = driver.findElements(By.cssSelector("[placeholder=\"Пароль\"]"));
        if (passwordFields.size() > 1) {
            passwordFields.get(1).sendKeys("Qwerty");
        }

        // Получаем кнопку «Войти» в МО авторизазии и нажимаем ее
        List<WebElement> buttonLogin = driver.findElements(By.cssSelector("#signin-form button[type='submit'].button_success.button_width_100"));
        if (buttonLogin.size() > 1) {
            buttonLogin.get(1).click();
        }

        // Убедиться, что появилось сообщение об ошибке, и его текст: «Ошибка. Вы ввели неверные данные авторизации».
        List<WebElement> authError = driver.findElements(By.cssSelector("span.auth__error.auth__error_top"));
        try {
            if (isBotCheckPresent()) {
                System.out.println("Появилась проверка на бота! Пропускаем тест.");
                return;
            }
            if (authError.size() > 1) {
                String result = authError.get(1).getText();
                System.out.println(result);
                Assert.assertEquals("Сообщение об ошибке не соответствует ожидаемому", "Ошибка. Вы ввели неверные данные авторизации", authError.get(1).getText());
            }
        } catch (Exception e) {
            System.out.println("Ошибка авторизации не найдена");
        }


        // Пауза чтобы увидеть результат
        Thread.sleep(3000); // 3 секунды для проверки
    }

    private boolean isBotCheckPresent() {
        try {
            String pageSource = driver.getPageSource().toLowerCase();
            return pageSource.contains("робот") ||
                    pageSource.contains("бот") ||
                    pageSource.contains("капч") ||
                    pageSource.contains("captcha") ||
                    pageSource.contains("recaptcha") ||
                    pageSource.contains("не робот") ||
                    pageSource.contains("подтвердите");
        } catch (Exception e) {
            return false;
        }
    }

    @After
    public void tearDown() {
        driver.quit();
    }
}