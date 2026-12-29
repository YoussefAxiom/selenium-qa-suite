package com.ace.qa.pages.internet;

import com.ace.qa.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** /tables - two tables that re-sort when a column header is clicked. */
public class SortableTablesPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public SortableTablesPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds()));
    }

    public SortableTablesPage open() {
        driver.get(Config.internetBaseUrl() + "/tables");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("table1")));
        return this;
    }

    public List<String> headers(String tableId) {
        List<String> out = new ArrayList<>();
        for (WebElement th : driver.findElements(By.cssSelector("#" + tableId + " thead th"))) {
            out.add(th.getText().trim());
        }
        return out;
    }

    public List<String> column(String tableId, int columnIndex) {
        List<String> out = new ArrayList<>();
        for (WebElement row : driver.findElements(By.cssSelector("#" + tableId + " tbody tr"))) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() > columnIndex) {
                out.add(cells.get(columnIndex).getText().trim());
            }
        }
        return out;
    }

    public int rowCount(String tableId) {
        return driver.findElements(By.cssSelector("#" + tableId + " tbody tr")).size();
    }

    /** Clicks the header cell whose text matches, then waits for the re-sort to land. */
    public void clickHeader(String tableId, String headerText) {
        List<String> before = column(tableId, 0);
        for (WebElement th : driver.findElements(By.cssSelector("#" + tableId + " thead th"))) {
            if (th.getText().trim().equalsIgnoreCase(headerText)) {
                th.click();
                wait.until(d -> !column(tableId, 0).equals(before));
                return;
            }
        }
        throw new IllegalStateException("Header '" + headerText + "' not found in " + tableId);
    }
}
