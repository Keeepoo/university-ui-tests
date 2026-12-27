package ru.university.tests.web;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.*;
import ru.university.utils.*;
import java.time.Duration;

public abstract class BaseWebTest {
    protected WebDriver driver;
    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Config.flag("web.headless")) options.addArguments("--headless=new");
        options.addArguments("--window-size=1440,1000");
        // Selenium Manager automatically resolves the Chrome driver.
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
    }
    @AfterMethod(alwaysRun = true)
    public void stopBrowser(ITestResult result) {
        try { Artifacts.onFailure(driver, result); }
        finally { if (driver != null) { driver.quit(); driver = null; } }
    }
}
