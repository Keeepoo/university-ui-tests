package ru.university.pages.web;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import ru.university.utils.Config;
import java.time.Duration;

public class BookPage {
    private final WebDriver driver;
    public BookPage(WebDriver driver) { this.driver = driver; }
    public BookPage loaded() {
        new WebDriverWait(driver, Duration.ofSeconds(Config.number("web.timeout")))
            .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product_main h1")));
        return this;
    }
    public String title() { return driver.findElement(By.cssSelector(".product_main h1")).getText(); }
    public String price() { return driver.findElement(By.cssSelector(".product_main .price_color")).getText(); }
    public String availability() { return driver.findElement(By.cssSelector(".product_main .availability")).getText(); }
    public String upc() { return driver.findElement(By.xpath("//th[normalize-space()='UPC']/following-sibling::td")).getText(); }
    public CatalogPage goHome() { driver.findElement(By.cssSelector(".breadcrumb a")).click(); return new CatalogPage(driver).loaded(); }
}
