package com.ace.qa.pages.ae;

import com.ace.qa.support.Dom;
import com.ace.qa.support.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;

/** One product tile on the catalogue page. */
public class ProductCard {

    private static final By NAME = By.cssSelector(".productinfo p");
    private static final By PRICE = By.cssSelector(".productinfo h2");
    private static final By ADD_TO_CART = By.cssSelector(".productinfo a.add-to-cart");
    private static final By DETAILS_LINK = By.cssSelector("a[href^='/product_details/']");

    private final WebDriver driver;
    private final WebElement root;

    public ProductCard(WebDriver driver, WebElement root) {
        this.driver = driver;
        this.root = root;
    }

    public String name() {
        return Dom.cleanText(driver, root.findElement(NAME));
    }

    public String priceText() {
        return Dom.cleanText(driver, root.findElement(PRICE));
    }

    public BigDecimal price() {
        return Money.parse(priceText());
    }

    public String productId() {
        return root.findElement(ADD_TO_CART).getAttribute("data-product-id");
    }

    public boolean isOutOfStock() {
        return Dom.cleanText(driver, root).toLowerCase().contains("out of stock");
    }

    /** Clicks the tile's own "Add to cart" and waits for the confirmation modal. */
    public void addToCart() {
        WebElement button = root.findElement(ADD_TO_CART);
        Dom.scrollTo(driver, button);
        button.click();
        new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#cartModal .modal-body")));
    }

    public void openDetails() {
        root.findElement(DETAILS_LINK).click();
    }

    public WebElement root() {
        return root;
    }
}
