package com.ace.qa.pages.ae;

import com.ace.qa.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/** https://automationexercise.com/ - the storefront landing page. */
public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds()));
    }

    public HomePage open() {
        driver.get(Config.aeBaseUrl() + "/");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".features_items")));
        return this;
    }

    public String title() {
        return driver.getTitle().trim();
    }

    public List<String> navigationLabels() {
        return driver.findElements(By.cssSelector(".navbar-nav a")).stream()
                .map(e -> com.ace.qa.support.Dom.cleanText(driver, e))
                .filter(t -> !t.isEmpty())
                .collect(Collectors.toList());
    }

    public List<ProductCard> featuredProducts() {
        return driver.findElements(By.cssSelector(".features_items .product-image-wrapper")).stream()
                .map(e -> new ProductCard(driver, e))
                .collect(Collectors.toList());
    }

    public ProductsPage openProducts() {
        driver.findElement(By.cssSelector("a[href='/products']")).click();
        wait.until(ExpectedConditions.urlContains("/products"));
        return new ProductsPage(driver);
    }

    public CartPage openCart() {
        driver.findElement(By.cssSelector("a[href='/view_cart']")).click();
        wait.until(ExpectedConditions.urlContains("/view_cart"));
        return new CartPage(driver);
    }
}
