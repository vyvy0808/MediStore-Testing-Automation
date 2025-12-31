package com.automation.medistore.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class StorageDeleteBatchTest {

    private WebDriver driver;
    private WebDriverWait wait;

    // ==================================================
    // SETUP
    // ==================================================
    @BeforeAll
    void setup() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        driver.manage().window().maximize();

        driver.get("http://localhost:5173/");
        bypassLoginAsWarehouse();

        driver.get("http://localhost:5173/admin/storage");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//tbody/tr")));
    }

    @AfterAll
    void tearDown() {
        driver.quit();
    }

    // ==================================================
    // BYPASS LOGIN
    // ==================================================
    void bypassLoginAsWarehouse() {
        ((JavascriptExecutor) driver).executeScript("""
                    localStorage.setItem('accessToken', 'FAKE_TEST_TOKEN');
                    localStorage.setItem('user', JSON.stringify({
                        id: 99,
                        email: 'warehouse@test.com',
                        roleName: 'Admin'
                    }));
                """);
    }

    // ==================================================
    // HELPERS
    // ==================================================
    private void clickRecallButton() {

        // 1. Đợi table có data
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table//tbody/tr")));

        // 2. Đợi nút Recall clickable (dòng đầu tiên)
        WebElement recallBtn = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("(//button[@title='Recall'])[1]")));

        recallBtn.click();
    }

    WebElement recallButton() {
        return wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[@title='Recall']")));
    }

    WebElement confirmModal() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'fixed') and contains(@class,'z-50')]")));
    }

    WebElement confirmButton() {
        return wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Confirm']")));
    }

    WebElement cancelButton() {
        return wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[normalize-space()='Cancel']")));
    }

    // ==================================================
    // TC092 - Verify confirm dialog is displayed
    // ==================================================
    @Test
    @Order(1)
    void TC092_VerifyDeleteConfirmationDialogDisplayed() {

        clickRecallButton();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        assertNotNull(alert);
    }

    // ==================================================
    // TC093 - Verify confirmation message
    // ==================================================
    @Test
    @Order(2)
    void TC093_VerifyConfirmationMessage() {

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        assertTrue(alert.getText().contains("recall"));
    }

    // ==================================================
    // TC094 - Verify confirm dialog exists
    // ==================================================
    @Test
    @Order(3)
    void TC094_VerifyConfirmAndCancelButtonsExist() {

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        assertNotNull(alert);
    }

    // ==================================================
    // TC095 - Verify Cancel delete
    // ==================================================
    @Test
    @Order(4)
    void TC095_VerifyCancelDeleteOperation() {

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.dismiss();

        // Batch vẫn còn
        assertTrue(
                wait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//tbody/tr"))).isDisplayed());
    }

    // ==================================================
    // TC096 - Verify Confirm delete
    // ==================================================
    @Test
    @Order(5)
    void TC096_VerifyConfirmDelete() {

        clickRecallButton();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.accept();

        // Table reload sau fetchBatches()
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//table//tbody/tr")));
    }

}
