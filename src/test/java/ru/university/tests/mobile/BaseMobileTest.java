package ru.university.tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.ITestResult;
import org.testng.annotations.*;
import ru.university.utils.*;
import java.net.URI;
import java.time.Duration;

public abstract class BaseMobileTest {
    protected AndroidDriver driver;
    @BeforeMethod(alwaysRun = true)
    public void startApp() throws Exception {
        UiAutomator2Options options = new UiAutomator2Options()
            .setDeviceName(Config.get("mobile.deviceName")).setUdid(Config.get("mobile.udid"))
            .setAppPackage(Config.get("mobile.appPackage")).setAppActivity(Config.get("mobile.appActivity"))
            .setAppWaitActivity("org.wikipedia.*").setLanguage("en").setLocale("US")
            .setNoReset(false).setFullReset(false).setAutoGrantPermissions(true)
            .setNewCommandTimeout(Duration.ofSeconds(120));
        if (!Config.get("mobile.app").isBlank()) options.setApp(Config.get("mobile.app"));
        // Reset app data for each scenario; use a dedicated test emulator.
        driver = new AndroidDriver(URI.create(Config.get("mobile.serverUrl")).toURL(), options);
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
    }
    @AfterMethod(alwaysRun = true)
    public void stopApp(ITestResult result) {
        try { Artifacts.onFailure(driver, result); }
        finally { if (driver != null) { driver.quit(); driver = null; } }
    }
}
