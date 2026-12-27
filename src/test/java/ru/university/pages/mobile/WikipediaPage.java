package ru.university.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import ru.university.utils.Config;
import java.time.Duration;

public class WikipediaPage {
    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final By search = id("search_container");
    private final By input = id("search_src_text");
    private final By results = id("view_list_card_item_title");
    public WikipediaPage(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(Config.number("mobile.timeout")));
    }
    private static By id(String name) { return By.id(Config.get("mobile.appPackage") + ":id/" + name); }
    public WikipediaPage ready() {
        By skip = id("fragment_onboarding_skip_button");
        wait.until(ExpectedConditions.or(ExpectedConditions.visibilityOfElementLocated(skip),
            ExpectedConditions.visibilityOfElementLocated(search)));
        if (!driver.findElements(skip).isEmpty()) driver.findElement(skip).click();
        wait.until(ExpectedConditions.elementToBeClickable(search));
        return this;
    }
    public boolean searchVisible() { return driver.findElement(search).isDisplayed(); }
    public WikipediaPage search(String query) {
        wait.until(ExpectedConditions.elementToBeClickable(search)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(input)).sendKeys(query);
        wait.until(ExpectedConditions.visibilityOfElementLocated(results));
        return this;
    }
    private By exactResult(String title) {
        // Test data are fixed English titles without quote characters.
        return By.xpath("//*[@resource-id='" + Config.get("mobile.appPackage") +
            ":id/view_list_card_item_title' and @text='" + title + "']");
    }
    public String resultTitle(String title) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(exactResult(title))).getText();
    }
    public WikipediaPage openResult(String title) {
        wait.until(ExpectedConditions.elementToBeClickable(exactResult(title))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(id("page_web_view")));
        return this;
    }
    public String articleTitle(String expected) {
        // Read inside the article WebView via native accessibility, not the search result.
        By title = By.xpath("//*[@resource-id='" + Config.get("mobile.appPackage") +
            ":id/page_web_view']//*[@text='" + expected + "']");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(title)).getText();
    }
    public void clearSearch() {
        wait.until(ExpectedConditions.elementToBeClickable(id("search_close_btn"))).click();
        wait.until(d -> query().isEmpty());
        wait.until(ExpectedConditions.invisibilityOfElementLocated(results));
    }
    public String query() {
        WebElement field = driver.findElement(input);
        String text = field.getText();
        // UiAutomator may expose the hint as text for an empty EditText.
        String hint = field.getAttribute("hint");
        return text.equals(hint) ? "" : text;
    }
    public int resultCount() { return driver.findElements(results).size(); }
}
