package com.automation.medistore.tests;

import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SearchAutomationTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeAll
    void setupAll() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @BeforeEach
    void navigateAndLogin() {
        driver.get("http://localhost:5173"); // FE URL
    }

    WebElement getSearchInput() {
        try {
            return wait.until(ExpectedConditions
                    .visibilityOfElementLocated(By.cssSelector("input[placeholder*='Search medicine']")));
        } catch (TimeoutException e) {
            fail(String.format(
                    "SearchAutomationTest.getSearchInput ? BUG: Search input not found ==> expected: <%s> but was: <%s>",
                    "Search input displayed", "Not displayed"));
            return null;
        }
    }

    void performSearch(String keyword) {
        try {
            WebElement input = getSearchInput();
            input.clear();
            input.sendKeys(keyword);
            WebElement searchIcon = wait
                    .until(ExpectedConditions.elementToBeClickable(By.cssSelector("svg.cursor-pointer")));
            searchIcon.click();
        } catch (TimeoutException | NoSuchElementException e) {
            fail(String.format(
                    "SearchAutomationTest.performSearch ? BUG: Failed to perform search ==> expected: <%s> but was: <%s>",
                    "Search works", "Search failed"));
        }
    }

    List<WebElement> waitForProductCardsOrNoResult() {
        try {
            return wait.until(driver -> {
                List<WebElement> cards = driver.findElements(By.cssSelector("div[data-testid='product-card']"));
                if (!cards.isEmpty())
                    return cards;
                WebElement noResult = driver.findElement(By.xpath("//*[text()='No products found.']"));
                if (noResult.isDisplayed())
                    return cards; // empty list
                return null;
            });
        } catch (TimeoutException | NoSuchElementException e) {
            fail(String.format(
                    "SearchAutomationTest.waitForProductCardsOrNoResult ? BUG: Product cards or 'No products found.' message not loaded ==> expected: <%s> but was: <%s>",
                    "Cards or no result displayed", "Not displayed"));
            return null;
        }
    }

    // ===================== TC026 =====================
    @Test
    void TC026_verifySearchInterfaceDisplayed() {
        WebElement input = getSearchInput();
        if (!input.isDisplayed()) {
            fail("SearchAutomationTest.TC026_verifySearchInterfaceDisplayed ? BUG: Search input not displayed ==> expected: <displayed> but was: <not displayed>");
        }
        try {
            WebElement searchBtn = driver.findElement(By.cssSelector("button[data-testid='search-btn']"));
            if (!searchBtn.isDisplayed()) {
                fail("SearchAutomationTest.TC026_verifySearchInterfaceDisplayed ? BUG: Search button not displayed ==> expected: <displayed> but was: <not displayed>");
            }
            WebElement brandSelect = driver.findElement(By.cssSelector("select[name='brand']"));
            if (!brandSelect.isDisplayed()) {
                fail("SearchAutomationTest.TC026_verifySearchInterfaceDisplayed ? BUG: Brand select not displayed ==> expected: <displayed> but was: <not displayed>");
            }
        } catch (NoSuchElementException e) {
            fail(String.format(
                    "SearchAutomationTest.TC026_verifySearchInterfaceDisplayed ? BUG: Some search interface elements missing ==> expected: <%s> but was: <%s>",
                    "All elements displayed", "Missing elements"));
        }
    }

    // ===================== TC027 =====================
    @Test
    void TC027_validateEmptySearch() {
        getSearchInput().clear();
        try {
            driver.findElement(By.cssSelector("button[data-testid='search-btn']")).click();
            WebElement msg = wait.until(ExpectedConditions
                    .visibilityOfElementLocated(By.xpath("//*[text()='Please enter a valid keyword or filter.']")));
            if (!msg.isDisplayed()) {
                fail("SearchAutomationTest.TC027_validateEmptySearch ? BUG: Validation message for empty search not displayed ==> expected: <displayed> but was: <not displayed>");
            }
        } catch (TimeoutException | NoSuchElementException e) {
            fail(String.format(
                    "SearchAutomationTest.TC027_validateEmptySearch ? BUG: Validation message missing ==> expected: <%s> but was: <%s>",
                    "Validation message displayed", "Missing"));
        }
    }

    // ===================== TC028 =====================
    @Test
    void TC028_searchWithValidKeyword() {
        performSearch("Para");
        List<WebElement> cards = waitForProductCardsOrNoResult();
        if (cards.isEmpty()) {
            fail("SearchAutomationTest.TC028_searchWithValidKeyword ? BUG: No product found for keyword 'Para' ==> expected: <at least one product> but was: <0 products>");
        } else if (!cards.get(0).getText().toLowerCase().contains("para")) {
            fail(String.format(
                    "SearchAutomationTest.TC028_searchWithValidKeyword ? BUG: First product does not contain 'Para' ==> expected: <%s> but was: <%s>",
                    "'Para' in product name", cards.get(0).getText()));
        }
    }

    // ===================== TC029 =====================
    @Test
    void TC029_searchNoMatchingMedicine() {
        performSearch("kfjsk");
        List<WebElement> cards = waitForProductCardsOrNoResult();
        if (!cards.isEmpty()) {
            fail(String.format(
                    "SearchAutomationTest.TC029_searchNoMatchingMedicine ? BUG: Expected no product cards for non-existing keyword ==> expected: <%s> but was: <%s>",
                    "0 products", cards.size()));
        }
        try {
            WebElement msg = driver.findElement(By.xpath("//*[text()='No products found.']"));
            if (!msg.isDisplayed()) {
                fail("SearchAutomationTest.TC029_searchNoMatchingMedicine ? BUG: 'No products found.' message not displayed ==> expected: <displayed> but was: <not displayed>");
            }
        } catch (NoSuchElementException e) {
            fail("SearchAutomationTest.TC029_searchNoMatchingMedicine ? BUG: 'No products found.' message missing ==> expected: <exists> but was: <missing>");
        }
    }

    // ===================== TC031 =====================
    @Test
    void TC031_verifyPagination() {
        performSearch("Para");
        List<WebElement> cards = waitForProductCardsOrNoResult();
        if (cards.size() > 10) {
            fail(String.format(
                    "SearchAutomationTest.TC031_verifyPagination ? BUG: More than 10 products on first page ==> expected: <%s> but was: <%s>",
                    "<=10 products", cards.size()));
        }
        try {
            List<WebElement> nextBtns = driver.findElements(By.xpath("//button[normalize-space()='Next']"));
            if (!nextBtns.isEmpty()) {
                nextBtns.get(0).click();
                List<WebElement> nextCards = waitForProductCardsOrNoResult();
                if (nextCards.isEmpty()) {
                    fail("SearchAutomationTest.TC031_verifyPagination ? BUG: No products on next page ==> expected: <at least one product> but was: <0 products>");
                }
            }
        } catch (NoSuchElementException e) {
            fail("SearchAutomationTest.TC031_verifyPagination ? BUG: Pagination button missing ==> expected: <exists> but was: <missing>");
        }
    }

    // ===================== TC032 =====================
    @Test
    void TC032_verifySorting() {
        performSearch("Para");
        try {
            WebElement sort = driver.findElement(By.cssSelector("select[name='sort']"));
            sort.sendKeys("Price");
            sort.sendKeys(Keys.ENTER);

            List<WebElement> cards = waitForProductCardsOrNoResult();
            double prevPrice = 0;
            for (WebElement c : cards) {
                double price = Double.parseDouble(
                        c.findElement(By.cssSelector("span[data-testid='price']")).getText().replace("$", ""));
                if (price < prevPrice) {
                    fail(String.format(
                            "SearchAutomationTest.TC032_verifySorting ? BUG: Products not sorted by price ascending ==> expected: <%s> but was: <%s>",
                            "ascending", "descending at product price " + price));
                }
                prevPrice = price;
            }
        } catch (NoSuchElementException | TimeoutException e) {
            fail("SearchAutomationTest.TC032_verifySorting ? BUG: Sorting select missing or failed ==> expected: <exists and works> but was: <missing/fail>");
        }
    }

    // ===================== TC034 =====================
    @Test
    void TC034_viewDetailsNavigation() {
        performSearch("Para");
        List<WebElement> cards = waitForProductCardsOrNoResult();
        if (cards.isEmpty()) {
            fail("SearchAutomationTest.TC034_viewDetailsNavigation ? BUG: No products to view details ==> expected: <at least one product> but was: <0 products>");
        } else {
            try {
                cards.get(0).findElement(By.cssSelector("button[data-testid='view-details']")).click();
                WebElement header = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[text()='Medicine Details']")));
                if (!header.isDisplayed()) {
                    fail("SearchAutomationTest.TC034_viewDetailsNavigation ? BUG: Details page header not displayed ==> expected: <displayed> but was: <not displayed>");
                }
            } catch (TimeoutException | NoSuchElementException e) {
                fail("SearchAutomationTest.TC034_viewDetailsNavigation ? BUG: Details page not loaded ==> expected: <loaded> but was: <not loaded>");
            }
        }
    }

    // ===================== TC035 =====================
    @Test
    void TC035_verifyDetailsReadOnly() {
        performSearch("Para");
        List<WebElement> cards = waitForProductCardsOrNoResult();
        if (!cards.isEmpty()) {
            try {
                cards.get(0).findElement(By.cssSelector("button[data-testid='view-details']")).click();
                WebElement nameInput = wait
                        .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[name='name']")));
                if (nameInput.getAttribute("readonly") == null) {
                    fail("SearchAutomationTest.TC035_verifyDetailsReadOnly ? BUG: Name input not read-only ==> expected: <readonly> but was: <editable>");
                }
                WebElement unitInput = driver.findElement(By.cssSelector("input[name='unit']"));
                if (unitInput.getAttribute("readonly") == null) {
                    fail("SearchAutomationTest.TC035_verifyDetailsReadOnly ? BUG: Unit input not read-only ==> expected: <readonly> but was: <editable>");
                }
                WebElement priceInput = driver.findElement(By.cssSelector("input[name='price']"));
                if (priceInput.getAttribute("readonly") == null) {
                    fail("SearchAutomationTest.TC035_verifyDetailsReadOnly ? BUG: Price input not read-only ==> expected: <readonly> but was: <editable>");
                }
            } catch (TimeoutException | NoSuchElementException e) {
                fail("SearchAutomationTest.TC035_verifyDetailsReadOnly ? BUG: Details fields missing or not read-only ==> expected: <exists and readonly> but was: <missing or editable>");
            }
        }
    }

    @AfterAll
    void tearDown() {
        if (driver != null)
            driver.quit();
    }
}
