package com.ace.qa.pages.ae;

import com.ace.qa.config.Config;
import com.ace.qa.support.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** /view_cart - the basket and its totals. */
public class CartPage {

    private static final By TABLE = By.cssSelector("#cart_info table");
    private static final By ROWS = By.cssSelector("#cart_info table tbody tr");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds()));
    }

    public CartPage open() {
        driver.get(Config.aeBaseUrl() + "/view_cart");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("cart_info")));
        return this;
    }

    public boolean isEmpty() {
        return driver.findElements(By.id("empty_cart")).stream().anyMatch(WebElement::isDisplayed);
    }

    public List<CartLine> lines() {
        List<CartLine> lines = new ArrayList<>();
        for (WebElement row : driver.findElements(ROWS)) {
            lines.add(new CartLine(driver, row));
        }
        return lines;
    }

    public int lineCount() {
        return driver.findElements(ROWS).size();
    }

    public BigDecimal sumOfLineTotals() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartLine line : lines()) {
            total = total.add(line.lineTotal());
        }
        return total;
    }

    public CartPage deleteFirstLine() {
        int before = lineCount();
        List<WebElement> deleteLinks = driver.findElements(By.cssSelector("#cart_info table tbody tr td.cart_delete a"));
        if (deleteLinks.isEmpty()) {
            throw new IllegalStateException("There is no cart line to delete");
        }
        com.ace.qa.support.Dom.scrollTo(driver, deleteLinks.get(0));
        deleteLinks.get(0).click();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(d -> d.findElements(ROWS).size() == before - 1);
        return this;
    }

    /** One row of the cart table. */
    public static class CartLine {

        private final WebDriver driver;
        private final WebElement row;

        CartLine(WebDriver driver, WebElement row) {
            this.driver = driver;
            this.row = row;
        }

        public String name() {
            return com.ace.qa.support.Dom.cleanText(driver, row.findElement(By.cssSelector("td.cart_description h4 a")));
        }

        public String priceText() {
            return com.ace.qa.support.Dom.cleanText(driver, row.findElement(By.cssSelector("td.cart_price p")));
        }

        public BigDecimal price() {
            return Money.parse(priceText());
        }

        public int quantity() {
            return Integer.parseInt(com.ace.qa.support.Dom
                    .cleanText(driver, row.findElement(By.cssSelector("td.cart_quantity button"))));
        }

        public String lineTotalText() {
            return com.ace.qa.support.Dom.cleanText(driver, row.findElement(By.cssSelector("td.cart_total p.cart_total_price")));
        }

        public BigDecimal lineTotal() {
            return Money.parse(lineTotalText());
        }

        public String productId() {
            return row.findElement(By.cssSelector("td.cart_delete a")).getAttribute("data-product-id");
        }
    }
}
