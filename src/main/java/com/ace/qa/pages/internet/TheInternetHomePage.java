package com.ace.qa.pages.internet;

import com.ace.qa.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/** https://the-internet.herokuapp.com - optional, separately scoped demo. */
public class TheInternetHomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public TheInternetHomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds()));
    }

    /** The demo's host can take a while to wake up, so one slow load gets a second try. */
    public TheInternetHomePage open() {
        try {
            load();
        } catch (org.openqa.selenium.TimeoutException firstTry) {
            load();
        }
        return this;
    }

    private void load() {
        driver.get(Config.internetBaseUrl() + "/");
        new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds() + 20))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#content ul li a")));
    }

    public List<String> exampleNames() {
        return driver.findElements(By.cssSelector("#content ul li a")).stream()
                .map(e -> e.getText().trim())
                .collect(Collectors.toList());
    }

    public SortableTablesPage openSortableTables() {
        for (WebElement link : driver.findElements(By.cssSelector("#content ul li a"))) {
            if (link.getText().trim().equalsIgnoreCase("Sortable Data Tables")) {
                link.click();
                wait.until(ExpectedConditions.urlContains("/tables"));
                return new SortableTablesPage(driver);
            }
        }
        throw new IllegalStateException("Link 'Sortable Data Tables' not found on the-internet home page");
    }
}
