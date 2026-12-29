package com.ace.qa.core;

import com.ace.qa.config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.time.Duration;

/** Creates one Chrome session per test method and keeps it reachable for failure screenshots. */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> CURRENT = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static WebDriver create() {
        if (!"chrome".equalsIgnoreCase(Config.browser())) {
            throw new IllegalArgumentException("Only chrome is wired up in this project, got: " + Config.browser());
        }
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        // No sandbox-disabling and no wildcard debugging origins: Chrome keeps its
        // protections on. The suite runs as an ordinary user in an isolated environment.
        options.addArguments(
                "--disable-dev-shm-usage",
                "--disable-gpu",
                "--window-size=1920,1080",
                "--lang=en-US",
                "--disable-notifications");
        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(Config.timeoutSeconds() + 20));
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(Config.timeoutSeconds()));
        driver.manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
        CURRENT.set(driver);
        return driver;
    }

    public static WebDriver current() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
