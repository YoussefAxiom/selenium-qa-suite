package com.ace.qa.core;

import com.ace.qa.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;
import java.util.List;

/** Shared setup/teardown plus a few small waits every page object uses. */
public abstract class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        driver = DriverFactory.create();
        wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds()));
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        try {
            if (driver != null) {
                driver.quit();
            }
        } finally {
            DriverFactory.clear();
            driver = null;
        }
    }

    /** A demo site may open an ad page over the one we asked for; go back when that happens. */
    protected void stepBackFromInterstitialAd() {
        String url = driver.getCurrentUrl();
        if (url.contains("google_vignette") || url.contains("doubleclick")) {
            driver.navigate().back();
            waitForDocumentReady();
        }
    }

    protected void waitForDocumentReady() {
        wait.until(d -> "complete".equals(
                ((org.openqa.selenium.JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    protected boolean isPresent(By by) {
        List<WebElement> found = driver.findElements(by);
        return !found.isEmpty() && found.get(0).isDisplayed();
    }

    protected void closeIfPresent(By by) {
        try {
            WebElement element = new WebDriverWait(driver, Duration.ofSeconds(3))
                    .until(ExpectedConditions.elementToBeClickable(by));
            element.click();
        } catch (TimeoutException | org.openqa.selenium.ElementNotInteractableException ignored) {
            // Nothing to close: that is fine.
        }
    }
}
