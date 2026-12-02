package com.aos.web.tests.feature;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.time.Duration;

public class HomePageTest {
    WebDriver driver;
    WebDriverWait wait;
    final String HOME = "https://www.advantageonlineshopping.com/#/";
    private static final By[] SEARCH_OVERLAYS = {
            By.cssSelector("body > div.loader"),
            By.cssSelector("div.loadingOverlay"),
            By.cssSelector(".modal-backdrop"),
            By.id("chatBody")
    };

    @BeforeMethod
    public void start() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.ignoring(StaleElementReferenceException.class);
        driver.get(HOME);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("our_products")));
    }

    void search(String word) {
        clickSearchButton();
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("autoComplete")));
        input.clear();
        input.sendKeys(word, Keys.ENTER);
        // No URL wait here: the search results (including no-results) are verified in each test.
    }

    private void clickSearchButton() {
        By searchButton = By.id("menuSearch");
        for (By overlay : SEARCH_OVERLAYS) {
            wait.until(ExpectedConditions.invisibilityOfElementLocated(overlay));
        }

        WebElement search = wait.until(
                ExpectedConditions.visibilityOfElementLocated(searchButton)
        );
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                search
        );
        try {
            search.click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            WebElement currentSearch = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(searchButton)
            );
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].click();",
                    currentSearch
            );
        }
    }

    String page() {
        return driver.findElement(By.cssSelector("div[ui-view]")).getText().toUpperCase();
    }

    // Component TC-01: full product name
    @Test public void TC01_FullNameSearch() {
        search("HP Pavilion 15z Laptop");
        Assert.assertTrue(wait.until(d -> d.getCurrentUrl().contains("/search")
                && page().contains("HP PAVILION 15Z LAPTOP")));
    }

    // Component TC-02: partial keyword
    @Test public void TC02_PartialSearch() {
        search("Pavilion");
        Assert.assertTrue(wait.until(d -> d.getCurrentUrl().contains("/search")
                && page().contains("HP PAVILION")));
    }

    // Component TC-07: five Home categories
    @Test public void TC07_CategoriesVisible() {
        for (String name : new String[]{"speakers", "tablets", "laptops", "mice", "headphones"})
            Assert.assertTrue(driver.findElement(By.id(name + "Img")).isDisplayed(), name);
    }

    // Component TC-09: category page title
    @Test public void TC09_CategoryTitle() {
        driver.findElement(By.id("speakersImg")).click();
        wait.until(d -> d.getCurrentUrl().toLowerCase().contains("/category/speakers/"));
        Assert.assertTrue(page().contains("SPEAKERS"));
    }

    // Component TC-12: filter section on category page
    @Test public void TC12_FilterSection() {
        driver.findElement(By.id("speakersImg")).click();
        wait.until(d -> d.getCurrentUrl().toLowerCase().contains("/category/speakers/"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector("body > div.loader")
        ));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("div[ui-view]")));
        Assert.assertTrue(wait.until(ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector("div[ui-view]"), "FILTER")),
                "TC-12: Filter section should be visible");
    }

    // Component TC-39: searching for an unknown product shows the no-results message
    @Test public void TC39_NoResults() {
        search("unicorn");
        String result;
        try {
            result = wait.until(d -> page().contains("NO RESULTS FOR") ? page() : null);
        } catch (TimeoutException e) {
            Assert.fail("TC-39: No-results message did not appear. URL: " + driver.getCurrentUrl());
            return;
        }
        Assert.assertTrue(result.contains("UNICORN"),
                "TC-39: No-results message must include the search keyword");
    }

    @AfterMethod(alwaysRun = true)
    public void stop() { if (driver != null) driver.quit(); }
}
