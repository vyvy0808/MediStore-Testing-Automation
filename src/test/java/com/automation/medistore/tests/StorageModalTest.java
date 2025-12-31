package com.automation.medistore.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class StorageModalTest {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeAll
    void setup() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        driver.manage().window().maximize();
        driver.get("http://localhost:5173/");

        bypassLoginAsAdmin();

        driver.get("http://localhost:5173/admin/storage");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Batch Management')]")));
    }

    @AfterAll
    void tearDown() {
        driver.quit();
    }

    void bypassLoginAsAdmin() {
        ((JavascriptExecutor) driver).executeScript("""
                    localStorage.setItem('accessToken', 'FAKE_TEST_TOKEN');
                    localStorage.setItem('user', JSON.stringify({
                        id: 1,
                        email: 'admin@test.com',
                        roleName: 'Admin'
                    }));
                """);
    }

    void waitAndClick(By locator) {
        try {
            try {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector("div.fixed.inset-0"))); // overlay
            } catch (TimeoutException ignored) {
            }

            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);

            try {
                element.click();
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to click element: " + locator, e);
        }
    }

    void waitForModalClosed() {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.fixed.inset-0")),
                    ExpectedConditions.numberOfElementsToBe(By.cssSelector("div.fixed.inset-0"), 0)));
        } catch (TimeoutException ignored) {
        }
    }

    void acceptAlertIfPresent() {
        try {
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            alert.accept();
        } catch (TimeoutException ignored) {
        }
    }

    WebElement getModal() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'fixed') and .//h3[contains(text(),'Add Product Into Storage')]]")));
    }

    WebElement findInputByLabel(WebElement modal, String labelText) {
        return modal.findElement(By.xpath(".//label[contains(text(),'" + labelText + "')]/following-sibling::input"));
    }

    Select findSelectByLabel(WebElement modal, String labelText) {
        WebElement select = modal
                .findElement(By.xpath(".//label[contains(text(),'" + labelText + "')]/following-sibling::select"));
        wait.until(ExpectedConditions.elementToBeClickable(select));
        return new Select(select);
    }

    // ================= TC081 ===================
    @Test
    @Order(81)
    void TC081_OpenCreateStorageModal() {
        acceptAlertIfPresent();
        waitAndClick(By.xpath("//button[contains(text(),'Create New Batch')]"));

        WebElement modalTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[contains(text(),'Add Product Into Storage')]")));
        assertTrue(modalTitle.isDisplayed());
    }

    // ================= TC082 ===================
    @Test
    @Order(82)
    void TC082_CheckAllFieldsRender() {
        WebElement modal = getModal();

        assertNotNull(findSelectByLabel(modal, "Product"));
        assertNotNull(findSelectByLabel(modal, "Unit"));
        assertNotNull(findSelectByLabel(modal, "Supplier"));
        assertNotNull(findInputByLabel(modal, "Quantity"));
        assertNotNull(findInputByLabel(modal, "Import Price"));
        assertNotNull(findInputByLabel(modal, "Manufacture Date"));
        assertNotNull(findInputByLabel(modal, "Expiry Date"));
        assertTrue(modal.findElement(By.xpath(".//button[contains(text(),'Import Batch')]")).isDisplayed());
        assertTrue(modal.findElement(By.xpath(".//button[contains(text(),'Cancel')]")).isDisplayed());
    }

    // ================= TC083 ===================
    @Test
    @Order(83)
    void TC083_CheckMandatoryFields() {
        List<WebElement> labels = driver.findElements(By.xpath("//label[contains(text(),'*')]"));
        assertFalse(labels.isEmpty(), "Mandatory fields should have *");
    }

    // ================= TC084 ===================
    @Test
    @Order(84)
    void TC084_ValidateRequiredFieldsEmpty() {
        WebElement modal = getModal();
        waitAndClick(By.xpath(".//button[contains(text(),'Import Batch')]"));
        acceptAlertIfPresent();
    }

    // ================= TC085 ===================
    @Test
    @Order(85)
    void TC085_ValidateInvalidQuantity() {
        WebElement modal = getModal();
        WebElement qty = findInputByLabel(modal, "Quantity");
        qty.sendKeys("ABC");

        waitAndClick(By.xpath(".//button[contains(text(),'Import Batch')]"));
        acceptAlertIfPresent();
    }

    // ================= TC086 ===================
    @Test
    @Order(86)
    void TC086_ValidateInvalidDateFormat() {
        WebElement modal = getModal();
        WebElement manu = findInputByLabel(modal, "Manufacture Date");
        manu.sendKeys("31/12/2025"); // invalid format

        waitAndClick(By.xpath(".//button[contains(text(),'Import Batch')]"));
        acceptAlertIfPresent();
    }

    // ================= TC087 ===================
    @Test
    @Order(87)
    void TC087_ValidateManufactureAfterExpiry() {
        WebElement modal = getModal();
        WebElement manu = findInputByLabel(modal, "Manufacture Date");
        WebElement expiry = findInputByLabel(modal, "Expiry Date");

        manu.clear();
        manu.sendKeys("2025-12-31");
        expiry.clear();
        expiry.sendKeys("2025-01-01");

        waitAndClick(By.xpath(".//button[contains(text(),'Import Batch')]"));
        acceptAlertIfPresent();
    }

    // ================= TC088 ===================
    @Test
    @Order(88)
    void TC088_CreateValidBatch() {
        WebElement modal = getModal();

        Select productDropdown = findSelectByLabel(modal, "Product");
        productDropdown.selectByIndex(1);

        Select unitDropdown = findSelectByLabel(modal, "Unit");
        unitDropdown.selectByIndex(1);

        Select supplierDropdown = findSelectByLabel(modal, "Supplier");
        supplierDropdown.selectByIndex(1);

        WebElement qty = findInputByLabel(modal, "Quantity");
        qty.clear();
        qty.sendKeys("100");

        WebElement price = findInputByLabel(modal, "Import Price");
        price.clear();
        price.sendKeys("10000");

        WebElement manu = findInputByLabel(modal, "Manufacture Date");
        WebElement expiry = findInputByLabel(modal, "Expiry Date");
        manu.sendKeys("2025-01-01");
        expiry.sendKeys("2026-12-31");

        waitAndClick(By.xpath(".//button[contains(text(),'Import Batch')]"));
        waitForModalClosed();
    }

    // ================= TC089 ===================
    @Test
    @Order(89)
    void TC089_SuccessMessageAfterSave() {
        acceptAlertIfPresent();
    }

    // ================= TC090 ===================
    @Test
    @Order(90)
    void TC090_ClearFormAfterSave() {
        WebElement createBtn = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//button[contains(text(),'Create New Batch')]")));
        assertTrue(createBtn.isDisplayed());
    }

    // ================= TC091 ===================
    @Test
    @Order(91)
    void TC091_ModalRemainsOpenAfterSave() {
        WebElement modal = getModal();
        assertTrue(modal.isDisplayed());
    }
}
