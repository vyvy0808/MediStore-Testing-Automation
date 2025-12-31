package com.automation.medistore.tests;

import com.automation.medistore.page.LoginPage;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LoginTest {

    WebDriver driver;
    WebDriverWait wait;
    LoginPage loginPage;

    @BeforeEach
    void setup() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.get("http://localhost:5173/customer/home");
        loginPage = new LoginPage(driver);
    }

    @AfterEach
    void tearDown() {
        driver.quit();
    }

    /* ================= TEST CASES ================= */

    @Test
    @Order(1)
    void TC001_verifyLoginModalUI() {
        loginPage.openLoginModal();

        Assertions.assertDoesNotThrow(() -> {
            loginPage.enterEmail("test@email.com");
            loginPage.enterPassword("123456");
        }, "❌ BUG: Login modal UI missing input fields");
    }

    @Test
    @Order(2)
    void TC002_emptyEmailAndPassword() {
        loginPage.openLoginModal();
        loginPage.clickLogin();

        Assertions.assertTrue(
                loginPage.isAnyErrorMessageDisplayed(),
                "❌ BUG: No validation message when email & password are empty");
    }

    @Test
    @Order(3)
    void TC003_invalidEmailFormat() {
        loginPage.openLoginModal();
        loginPage.enterEmail("abc@@@");
        loginPage.enterPassword("12345678");
        loginPage.clickLogin();

        Assertions.assertTrue(
                loginPage.isAnyErrorMessageDisplayed(),
                "❌ BUG: No error message for invalid email format");
    }

    @Test
    @Order(4)
    void TC004_wrongPassword() {
        loginPage.openLoginModal();
        loginPage.enterEmail("customer1@gmail.com");
        loginPage.enterPassword("wrongPassword");
        loginPage.clickLogin();

        Assertions.assertTrue(
                loginPage.isAnyErrorMessageDisplayed(),
                "❌ BUG: No error message when login failed");
    }

    @Test
    @Order(5)
    void TC005_loginSuccess() {
        loginPage.openLoginModal();
        loginPage.enterEmail("customer1");
        loginPage.enterPassword("12345678");
        loginPage.clickLogin();

        wait.until(ExpectedConditions.or(
                ExpectedConditions.urlContains("/customer/home"),
                ExpectedConditions.urlContains("/admin")));

        Assertions.assertTrue(
                driver.getCurrentUrl().contains("/customer/home")
                        || driver.getCurrentUrl().contains("/admin"),
                "❌ BUG: User not redirected after successful login");
    }
}
