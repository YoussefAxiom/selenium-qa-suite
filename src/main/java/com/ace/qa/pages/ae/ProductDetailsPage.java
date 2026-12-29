package com.ace.qa.pages.ae;

import com.ace.qa.config.Config;
import com.ace.qa.support.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.math.BigDecimal;
import java.time.Duration;

/** /product_details/{id} - one product, with a quantity box. */
public class ProductDetailsPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ProductDetailsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds()));
    }

    public ProductDetailsPage open(String productId) {
        driver.get(Config.aeBaseUrl() + "/product_details/" + productId);
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".product-information h2")));
        return this;
    }

    public String name() {
        return driver.findElement(By.cssSelector(".product-information h2")).getText().trim();
    }

    public String priceText() {
        return driver.findElement(By.xpath("(//div[@class='product-information']//span/span)[1]")).getText().trim();
    }

    public BigDecimal price() {
        return Money.parse(priceText());
    }

    public ProductDetailsPage setQuantity(int quantity) {
        org.openqa.selenium.WebElement box = driver.findElement(By.id("quantity"));
        box.clear();
        box.sendKeys(String.valueOf(quantity));
        return this;
    }

    public ProductDetailsPage addToCart() {
        driver.findElement(By.cssSelector(".product-information button.cart")).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#cartModal .modal-body")));
        return this;
    }

    public CartPage viewCart() {
        driver.findElement(By.cssSelector("#cartModal a[href='/view_cart']")).click();
        wait.until(ExpectedConditions.urlContains("/view_cart"));
        return new CartPage(driver);
    }
}
