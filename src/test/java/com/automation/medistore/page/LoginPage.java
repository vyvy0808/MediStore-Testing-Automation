package com.automation.medistore.page;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

public class LoginPage {

    private WebDriver driver;
    private WebDriverWait wait;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /* ================= HEADER LOGIN ================= */

    public void openLoginModal() {
        // Click Login button trên HEADER (ở trên cùng)
        WebElement headerLoginBtn = wait
                .until(driver -> driver.findElements(By.xpath("//button[normalize-space()='Login']"))
                        .stream()
                        .filter(WebElement::isDisplayed)
                        .filter(btn -> btn.getLocation().getY() < 150) // HEADER
                        .findFirst()
                        .orElseThrow(() -> new NoSuchElementException("Header Login button not found")));

        headerLoginBtn.click();

        // Đợi modal overlay xuất hiện
        loginModal();
    }

    /* ================= MODAL ROOT ================= */

    private WebElement loginModal() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'fixed') and contains(@class,'inset-0')]")));
    }

    /* ================= INPUT FIELDS ================= */

    public void enterEmail(String email) {
        WebElement modal = loginModal();
        WebElement emailInput = modal.findElement(
                By.xpath(".//input[@placeholder='example@email.com']"));
        emailInput.clear();
        emailInput.sendKeys(email);
    }

    public void enterPassword(String password) {
        WebElement modal = loginModal();
        WebElement passwordInput = modal.findElement(
                By.xpath(".//input[@placeholder='Enter password']"));
        passwordInput.clear();
        passwordInput.sendKeys(password);
    }

    /* ================= LOGIN SUBMIT ================= */

    public void clickLogin() {
        WebElement modal = loginModal();

        WebElement submitBtn = modal.findElements(
                By.xpath(".//button[normalize-space()='Login']"))
                .stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Login submit button not found in modal"));

        if (!submitBtn.isEnabled()) {
            throw new AssertionError("❌ BUG: Login button is disabled unexpectedly");
        }

        submitBtn.click();
    }

    /* ================= ERROR MESSAGE ================= */

    public boolean isAnyErrorMessageDisplayed() {
        try {
            WebElement modal = loginModal();
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));

            List<WebElement> errors = shortWait.until(d -> modal.findElements(By.xpath(
                    ".//*[contains(text(),'Invalid') or " +
                            "contains(text(),'required') or " +
                            "contains(text(),'incorrect')]")));

            return !errors.isEmpty();
        } catch (TimeoutException e) {
            return false;
        }
    }
}
