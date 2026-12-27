package ru.university.pages.web;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import ru.university.utils.Config;
import java.time.Duration;

public class CatalogPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    private final By cards = By.cssSelector("article.product_pod");
    public CatalogPage(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(Config.number("web.timeout")));
    }
    public CatalogPage open() { driver.get(Config.get("web.baseUrl")); return loaded(); }
    public CatalogPage loaded() { wait.until(ExpectedConditions.visibilityOfElementLocated(cards)); return this; }
    public String heading() { return driver.findElement(By.cssSelector(".page-header h1")).getText(); }
    public int bookCount() { return driver.findElements(cards).size(); }
    public CatalogPage category(String name) {
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText(name))).click();
        wait.until(ExpectedConditions.textToBe(By.cssSelector(".page-header h1"), name));
        return loaded();
    }
    public String firstTitle() { return driver.findElement(By.cssSelector("article h3 a")).getAttribute("title"); }
    public BookPage openFirstBook() { driver.findElement(By.cssSelector("article h3 a")).click(); return new BookPage(driver).loaded(); }
    public CatalogPage next() { return paginate(".next a", "Page 2 of 50"); }
    public CatalogPage previous() { return paginate(".previous a", "Page 1 of 50"); }
    private CatalogPage paginate(String selector, String expected) {
        driver.findElement(By.cssSelector(selector)).click();
        wait.until(ExpectedConditions.textToBe(By.cssSelector(".pager .current"), expected));
        return loaded();
    }
    public String pageNumber() { return driver.findElement(By.cssSelector(".pager .current")).getText(); }
    public boolean allCardsHavePriceAndAvailability() {
        return driver.findElements(cards).stream().allMatch(card ->
            card.findElement(By.cssSelector(".price_color")).getText().matches("£[0-9]+\\.[0-9]{2}") &&
            card.findElement(By.cssSelector(".availability")).getText().contains("In stock"));
    }
}
