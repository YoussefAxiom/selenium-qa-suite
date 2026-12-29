package com.ace.qa.core;

import com.ace.qa.config.Config;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Saves a screenshot and the page source when a test fails, so a failure can be read later. */
public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverFactory.current();
        if (driver == null) {
            return;
        }
        String name = result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName();
        try {
            Path dir = Paths.get(Config.screenshotDir());
            Files.createDirectories(dir);
            Path png = dir.resolve(name + ".png");
            Files.write(png, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
            Files.write(dir.resolve(name + ".html"), driver.getPageSource().getBytes("UTF-8"));
            System.out.println("[listener] failure artifacts: " + png.toAbsolutePath());
        } catch (IOException | RuntimeException e) {
            System.out.println("[listener] could not capture failure artifacts: " + e.getMessage());
        }
    }
}
