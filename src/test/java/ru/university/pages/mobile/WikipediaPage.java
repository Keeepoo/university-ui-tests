package ru.university.pages.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.AppiumBy;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import ru.university.utils.Config;
import java.time.Duration;

public class WikipediaPage {
    private final AndroidDriver driver;
    private final WebDriverWait wait;
    private final By search = id("search_text_view");
    private final By input = id("search_src_text");
    private final String resultsRoot = "//*[@resource-id='" + Config.get("mobile.appPackage") + ":id/fragment_search_results']";
    private final By results = By.xpath(resultsRoot + "//*[@clickable='true']/android.widget.TextView[1]");
    public WikipediaPage(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(Config.number("mobile.timeout")));
        wait.ignoring(StaleElementReferenceException.class);
    }
    private static By id(String name) { return By.id(Config.get("mobile.appPackage") + ":id/" + name); }
    private final By searchTab = By.xpath("//*[@resource-id='org.wikipedia:id/main_nav_bar']//*[@text='Search']");
    private static By text(String value) { return AppiumBy.androidUIAutomator("new UiSelector().text(\"" + value + "\")"); }
    public WikipediaPage ready() {
        By legacySkip = id("fragment_onboarding_skip_button");
        By forward = AppiumBy.accessibilityId("Forward");
        wait.until(ExpectedConditions.or(ExpectedConditions.visibilityOfElementLocated(legacySkip),
            ExpectedConditions.visibilityOfElementLocated(forward),
            ExpectedConditions.visibilityOfElementLocated(search),
            ExpectedConditions.visibilityOfElementLocated(searchTab)));
        if (!driver.findElements(legacySkip).isEmpty()) {
            driver.findElement(legacySkip).click();
        } else if (!driver.findElements(forward).isEmpty()) {
            // Stable APK 50626 uses Compose onboarding with three screens.
            String[] headings = {"All the world's knowledge", "Data & Privacy", "Read in more than 300 languages"};
            for (String heading : headings) {
                wait.until(ExpectedConditions.visibilityOfElementLocated(text(heading)));
                wait.until(ExpectedConditions.elementToBeClickable(forward)).click();
                wait.until(ExpectedConditions.invisibilityOfElementLocated(text(heading)));
            }
            wait.until(ExpectedConditions.elementToBeClickable(text("Skip"))).click();
        }
        wait.until(ExpectedConditions.or(ExpectedConditions.visibilityOfElementLocated(search),
            ExpectedConditions.visibilityOfElementLocated(searchTab)));
        return this;
    }
    public boolean searchVisible() {
        return driver.findElements(search).stream().anyMatch(WebElement::isDisplayed) ||
            driver.findElements(searchTab).stream().anyMatch(WebElement::isDisplayed);
    }
    public WikipediaPage search(String query) {
        if (driver.findElements(search).isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(searchTab)).click();
        }
        // The first Search visit may show a widget promotion or a navigation tooltip.
        WebElement searchInput = wait.until(d -> {
            if (!driver.findElements(text("A Faster way to Search")).isEmpty()) {
                driver.findElement(AppiumBy.accessibilityId("Close")).click();
                return null;
            }
            if (!driver.findElements(text("Got it")).isEmpty()) {
                driver.findElement(text("Got it")).click();
                return null;
            }
            for (WebElement field : driver.findElements(input)) {
                if (field.isDisplayed()) return field;
            }
            for (WebElement bar : driver.findElements(search)) {
                if (bar.isDisplayed() && bar.isEnabled()) { bar.click(); break; }
            }
            return null;
        });
        searchInput.sendKeys(query);
        wait.until(ExpectedConditions.visibilityOfElementLocated(results));
        return this;
    }
    private By exactResult(String title) {
        // Test data are fixed English titles without quote characters.
        return By.xpath(resultsRoot + "//android.widget.TextView[@text='" + title + "']");
    }
    public String resultTitle(String title) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(exactResult(title))).getText();
    }
    public WikipediaPage openResult(String title) {
        wait.until(ExpectedConditions.elementToBeClickable(exactResult(title))).click();
        wait.until(d -> {
            // A seasonal promotion can cover the first opened article after a reset.
            if (!driver.findElements(AppiumBy.accessibilityId("Explore your Wikipedia Year in Review")).isEmpty()) {
                driver.findElement(AppiumBy.accessibilityId("Close")).click();
                return false;
            }
            return driver.findElements(id("page_web_view")).stream().anyMatch(WebElement::isDisplayed);
        });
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
