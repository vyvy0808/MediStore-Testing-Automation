package com.automation.medistore.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LogoutTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void setup() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.manage().window().maximize();

        driver.get("http://localhost:5173");

        bypassLoginAsCustomer(); // ⭐ bypass login UI
    }

    /**
     * ================== BYPASS LOGIN ==================
     * Giả lập user đã login bằng localStorage
     */
    void bypassLoginAsCustomer() {
        JavascriptExecutor js = (JavascriptExecutor) driver;

        js.executeScript("""
                    localStorage.setItem('accessToken', 'FAKE_TEST_TOKEN');
                    localStorage.setItem('user', JSON.stringify({
                        id: 1,
                        email: 'customer1@gmail.com',
                        roleName: 'Customer'
                    }));
                """);

        // Reload để FE nhận trạng thái login
        driver.navigate().refresh();

        // Đợi Logout button xuất hiện
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[normalize-space()='Logout']")));
    }

    // ===================== TC012 =====================
    @Test
    @Order(1)
    void TC012_verifyLogoutConfirmDialog() {
        driver.findElement(By.xpath("//button[normalize-space()='Logout']")).click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        String alertText = alert.getText();

        assertEquals("Are you sure you want to log out?", alertText,
                "BUG: Logout confirmation message is incorrect");

        alert.dismiss(); // Cancel
    }

    // ===================== TC013 =====================
    @Test
    @Order(2)
    void TC013_cancelDoesNotLogout() {
        driver.findElement(By.xpath("//button[normalize-space()='Logout']")).click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.dismiss();

        boolean stillLoggedIn = driver.findElements(
                By.xpath("//button[normalize-space()='Logout']")).size() > 0;

        assertTrue(stillLoggedIn,
                "BUG: User is logged out after clicking Cancel");
    }

    // ===================== TC014 + TC015 + TC016 =====================
    @Test
    @Order(3)
    void TC014_TC015_TC016_logoutFlow() {
        driver.findElement(By.xpath("//button[normalize-space()='Logout']")).click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.accept(); // OK

        // Verify login button visible
        boolean loginButtonVisible = wait
                .until(d -> d.findElements(By.xpath("//button[normalize-space()='Login']")).size() > 0);

        assertTrue(loginButtonVisible,
                "BUG: User is not redirected or still logged in after logout");

        // FE không có success toast
        boolean successMessageExists = driver.findElements(
                By.xpath("//*[contains(text(),'Logout successful')]")).size() > 0;

        assertFalse(successMessageExists,
                "BUG: Logout success message should not be shown");
    }

    @AfterEach
    void tearDown() {
        driver.quit();
    }
}
