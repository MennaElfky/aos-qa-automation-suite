package com.aos.web.tests.integration;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

public class HomeIntegrationTest {
    WebDriver driver;
    WebDriverWait wait;
    final String HOME = "https://www.advantageonlineshopping.com/#/";

    @BeforeClass
    public void startBrowser() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.ignoring(StaleElementReferenceException.class);
    }

    @BeforeMethod
    public void openHome() {
        driver.get(HOME);
        waitForHomeReady();
        By categoryCells = By.cssSelector("#our_products .categoryCell");
        WebDriverWait homeWait = new WebDriverWait(
                driver,
                Duration.ofSeconds(40)
        );
        try {
            homeWait.until(ExpectedConditions.numberOfElementsToBe(categoryCells, 5));
        } catch (TimeoutException timeout) {
            if (!driver.findElements(categoryCells).isEmpty()) {
                throw timeout;
            }
            driver.navigate().refresh();
            waitForHomeReady();
            homeWait.until(ExpectedConditions.numberOfElementsToBe(categoryCells, 5));
        }
    }

    private void waitForHomeReady() {
        wait.until(ExpectedConditions.jsReturnsValue(
                "return document.readyState === 'complete';"
        ));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".loader")
        ));
    }

    void openCategory(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        wait.until(ExpectedConditions.elementToBeClickable(By.id(lower + "Img"))).click();
        wait.until(d -> d.getCurrentUrl().toLowerCase(Locale.ROOT)
                .contains("/category/" + lower + "/"));
        Assert.assertTrue(wait.until(d -> d.findElement(By.cssSelector("div[ui-view]"))
                        .getText().toUpperCase(Locale.ROOT).contains(name.toUpperCase(Locale.ROOT))),
                name + " category did not load");
    }

    String openPopularProduct() {
        By viewDetailsLocator = By.cssSelector(
                "label[translate='View_details']"
        );
        wait.until(ExpectedConditions.presenceOfElementLocated(viewDetailsLocator));
        WebElement details = wait.until(
                ExpectedConditions.visibilityOfElementLocated(viewDetailsLocator)
        );
        WebElement productTile = details.findElement(By.xpath(
                "ancestor::div[starts-with(@name,'popular_item_')][1]"
        ));
        String productName = productTile.findElement(
                By.cssSelector("[name$='_name']")
        ).getText().trim();
        wait.until(ExpectedConditions.jsReturnsValue(
                "return document.readyState === 'complete';"
        ));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".loader")
        ));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                details
        );
        wait.until(ExpectedConditions.elementToBeClickable(details));
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();",
                details
        );
        wait.until(ExpectedConditions.urlContains("/product/"));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".loader")
        ));
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#Description h1")
        ));
        return productName;
    }

    // Home -> Speakers listing
    @Test public void test01_Speakers() {
        openCategory("Speakers");
    }

    // Home -> Laptops listing
    @Test public void test02_Laptops() {
        openCategory("Laptops");
    }

    // Home -> Headphones listing
    @Test public void test03_Headphones() {
        openCategory("Headphones");
    }

    // Home search -> matching search results
    @Test public void test04_SearchResults() {
        driver.navigate().to(HOME + "search/?viewAll="
                + URLEncoder.encode("Pavilion", StandardCharsets.UTF_8));
        wait.until(ExpectedConditions.jsReturnsValue(
                "return document.readyState === 'complete';"
        ));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.cssSelector(".loader")
        ));
        By firstProductLocator = By.cssSelector("a.productName");
        wait.until(ExpectedConditions.presenceOfElementLocated(firstProductLocator));
        WebElement firstProduct = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        firstProductLocator
                )
        );
        Assert.assertTrue(firstProduct.getText().toUpperCase(Locale.ROOT)
                .contains("HP PAVILION"));
        Assert.assertTrue(firstProduct.isDisplayed());
    }

    // Home popular item -> matching product details
    @Test public void test05_ProductDetails() {
        String name = openPopularProduct();
        String productTitle = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("#Description h1")
        )).getText().toUpperCase(Locale.ROOT);
        Assert.assertTrue(productTitle.contains(name.toUpperCase(Locale.ROOT)),
                "Opened a different product");
    }

    // Product details -> browser Back -> Home listing
    @Test public void test06_BackToHome() {
        openPopularProduct();
        driver.navigate().back();
        waitForHomeReady();
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("#popular_items [name='popular_item_21_name']")
        ));
        WebElement popularProduct = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("#popular_items [name='popular_item_21_name']")
                )
        );
        Assert.assertTrue(popularProduct.isDisplayed());
    }

    @AfterClass(alwaysRun = true)
    public void stopBrowser() {
        if (driver != null) driver.quit();
    }
}
