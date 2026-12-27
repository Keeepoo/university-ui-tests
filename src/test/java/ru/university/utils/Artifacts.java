package ru.university.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.Reporter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public final class Artifacts {
    private Artifacts() { }
    public static void onFailure(WebDriver driver, ITestResult result) {
        if (driver == null || result.isSuccess()) return;
        String name = result.getTestClass().getRealClass().getSimpleName() + "-" + result.getMethod().getMethodName() + "-" + System.nanoTime();
        Path dir = Path.of("target", "artifacts");
        try {
            Files.createDirectories(dir);
            Files.write(dir.resolve(name + ".png"), ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            Reporter.log("Screenshot: " + dir.resolve(name + ".png"), true);
        } catch (Exception e) { Reporter.log("Cannot save screenshot: " + e.getMessage(), true); }
        try {
            Files.createDirectories(dir);
            Files.writeString(dir.resolve(name + ".xml"), driver.getPageSource(), StandardCharsets.UTF_8);
        } catch (Exception e) { Reporter.log("Cannot save page source: " + e.getMessage(), true); }
    }
}
