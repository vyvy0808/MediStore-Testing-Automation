package com.automation.medistore.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class MedicineManagementTest {

    private WebDriver driver;
    private WebDriverWait wait;

    // ==================================================
    // SETUP & TEARDOWN
    // ==================================================
    @BeforeAll
    void setup() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        driver.manage().window().maximize();
        driver.get("http://localhost:5173/");

        bypassLoginAsAdmin();

        driver.get("http://localhost:5173/admin/medicines");

        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//*[contains(text(),'Product Management')]")));
    }

    @AfterAll
    void tearDown() {
        driver.quit();
    }

    // ==================================================
    // UTILITIES
    // ==================================================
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

    /** Chờ overlay modal biến mất (FIX ElementClickIntercepted) */

    // ================= Utility ===================
    void waitAndClick(By locator) {
        try {
            // 1️⃣ Chờ overlay modal ẩn đi nếu có
            try {
                wait.until(ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector("div.fixed.inset-0")));
            } catch (TimeoutException ignored) {
            }

            // 2️⃣ Chờ element xuất hiện và clickable
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));

            // 3️⃣ Scroll vào view
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);

            // 4️⃣ Click (fallback JS nếu bị chặn)
            try {
                element.click();
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to click element: " + locator, e);
        }
    }

    /** Chờ modal đóng, nhưng cho phép nếu overlay vẫn còn nhưng invisible */
    void waitForModalClosed() {
        try {
            wait.until(ExpectedConditions.or(
                    ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("div.fixed.inset-0")),
                    ExpectedConditions.numberOfElementsToBe(By.cssSelector("div.fixed.inset-0"), 0)));
        } catch (TimeoutException ignored) {
            // Nếu vẫn timeout, bỏ qua (vì FE modal có thể không còn overlay)
        }
    }

    // ================= TC036 ===================
    @Test
    @Order(36)
    void TC036_OpenCreateMedicineModal() {
        waitAndClick(By.xpath("//button[contains(text(),'Create New Product')]"));

        WebElement modalTitle = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//h2[contains(text(),'Create')]")));

        assertTrue(modalTitle.isDisplayed());
    }

    // ================= TC039 ===================
    @Test
    @Order(39)
    void TC039_EmptyProductNameValidation() {
        waitAndClick(By.xpath("//button[contains(text(),'Create Product')]"));

        try {
            // Chờ alert hiển thị
            Alert alert = wait.until(ExpectedConditions.alertIsPresent());
            assertTrue(alert.getText().contains("Missing required fields"));
            alert.accept(); // Đóng alert để test tiếp
        } catch (TimeoutException e) {
            fail("Expected alert for missing product name did not appear");
        }
    }

    @Test
    @Order(45)
    void TC045_CreateMedicineSuccess() {
        // Chọn Product Name + Product Code
        driver.findElement(By.xpath("//label[contains(text(),'Product Name')]/following::input[1]"))
                .sendKeys("AUTO MED TEST");

        driver.findElement(By.xpath("//label[contains(text(),'Product Code')]/following::input[1]"))
                .sendKeys("AUTO123");

        // ================= Category =================
        WebElement categorySelect = driver.findElement(
                By.xpath("//label[contains(text(),'Category')]/following::select[1]"));
        Select categoryDropdown = new Select(categorySelect);

        if (categoryDropdown.getOptions().stream().anyMatch(opt -> opt.getText().contains("Add new"))) {
            categoryDropdown.selectByVisibleText("➕ Add new category");

            // Wait modal hiện
            WebElement categoryModal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//h3[contains(text(),'Add New Category')]/ancestor::div[contains(@class,'fixed')]")));

            WebElement categoryNameInput = categoryModal.findElement(
                    By.xpath(".//input[@placeholder='Category name']"));
            categoryNameInput.sendKeys("AUTO CAT TEST");

            WebElement saveBtn = categoryModal.findElement(
                    By.xpath(".//button[text()='Save']"));
            saveBtn.click();

            // Wait modal đóng
            wait.until(ExpectedConditions.invisibilityOf(categoryModal));

            // Chọn lại category vừa tạo
            categoryDropdown.selectByVisibleText("AUTO CAT TEST");
        } else {
            categoryDropdown.selectByIndex(1); // chọn option đầu tiên
        }

        // ================= Brand =================
        WebElement brandSelect = driver.findElement(
                By.xpath("//label[contains(text(),'Brand')]/following::select[1]"));
        Select brandDropdown = new Select(brandSelect);

        if (brandDropdown.getOptions().stream().anyMatch(opt -> opt.getText().contains("Add new"))) {
            brandDropdown.selectByVisibleText("➕ Add new brand");

            WebElement brandModal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//h3[contains(text(),'Add New Brand')]/ancestor::div[contains(@class,'fixed')]")));

            WebElement brandNameInput = brandModal.findElement(
                    By.xpath(".//input[@placeholder='Brand name']"));
            brandNameInput.sendKeys("AUTO BRAND TEST");

            WebElement saveBtn = brandModal.findElement(By.xpath(".//button[text()='Save']"));
            saveBtn.click();

            wait.until(ExpectedConditions.invisibilityOf(brandModal));

            brandDropdown.selectByVisibleText("AUTO BRAND TEST");
        } else {
            brandDropdown.selectByIndex(1);
        }

        // ================= Units =================
        WebElement addUnitBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Add unit')]")));
        addUnitBtn.click();

        WebElement unitModal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//h3[contains(text(),'Add New Unit')]/ancestor::div[contains(@class,'fixed')]")));

        WebElement unitNameInput = unitModal.findElement(
                By.xpath(".//input[@placeholder='Unit name']"));
        unitNameInput.sendKeys("AUTO UNIT TEST");

        WebElement unitSaveBtn = unitModal.findElement(By.xpath(".//button[text()='Save']"));
        unitSaveBtn.click();

        wait.until(ExpectedConditions.invisibilityOf(unitModal));

        // Chọn unit vừa tạo
        WebElement unitSelect = driver.findElement(By.xpath("//select[contains(@class,'col-span-1')]"));
        Select unitDropdown = new Select(unitSelect);
        unitDropdown.selectByVisibleText("AUTO UNIT TEST");

        // Factor + Price
        driver.findElement(By.xpath("//input[@placeholder='Factor']")).sendKeys("1");
        driver.findElement(By.xpath("//input[@placeholder='Price']")).sendKeys("10000");

        // Click Create Product
        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Create Product')]")));
        createBtn.click();

        // Wait modal đóng
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//div[@class='fixed inset-0']") // overlay modal
        ));
    }

    // ================= TC054 ===================
    @Test
    @Order(54)
    void TC054_OpenUpdateMedicineModal() {
        waitForModalClosed();
        waitAndClick(By.xpath("//button[normalize-space()='Edit']"));

        WebElement modalTitle = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//h2[contains(text(),'Update')]")));

        assertTrue(modalTitle.isDisplayed());
    }

    // ================= TC059 ===================
    @Test
    @Order(59)
    void TC059_UpdateMedicine() {
        WebElement nameInput = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.xpath("//label[contains(text(),'Product Name')]/following::input[1]")));

        nameInput.clear();
        nameInput.sendKeys("AUTO MED UPDATED");

        waitAndClick(By.xpath("//button[contains(text(),'Save') or contains(text(),'Update')]"));

        waitForModalClosed();
    }

    // ================= TC065 ===================
    @Test
    @Order(65)
    void TC065_ToggleActive() {
        waitForModalClosed();

        WebElement toggleBtn = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[contains(text(),'Activate') or contains(text(),'Deactivate')]")));

        String before = toggleBtn.getText();
        waitAndClick(By.xpath("//button[contains(text(),'Activate') or contains(text(),'Deactivate')]"));

        wait.until(ExpectedConditions.not(
                ExpectedConditions.textToBePresentInElement(toggleBtn, before)));

        assertNotEquals(before, toggleBtn.getText());
    }
}
