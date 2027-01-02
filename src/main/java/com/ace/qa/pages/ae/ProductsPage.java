package com.ace.qa.pages.ae;

import com.ace.qa.config.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/** /products - the full catalogue plus the category sidebar. */
public class ProductsPage {

    private static final By TILES = By.cssSelector(".features_items .product-image-wrapper");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public ProductsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Config.timeoutSeconds()));
    }

    public ProductsPage open() {
        driver.get(Config.aeBaseUrl() + "/products");
        wait.until(ExpectedConditions.visibilityOfElementLocated(TILES));
        return this;
    }

    public List<ProductCard> products() {
        return driver.findElements(TILES).stream().map(e -> new ProductCard(driver, e)).collect(Collectors.toList());
    }

    public List<String> productNames() {
        return products().stream().map(ProductCard::name).collect(Collectors.toList());
    }

    public ProductCard productAt(int index) {
        return products().get(index);
    }

    public ProductCard productNamed(String name) {
        return products().stream()
                .filter(p -> p.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No product named '" + name + "' on /products"));
    }

    /** Adds one tile to the cart and dismisses the "Added!" modal. */
    public ProductsPage addToCart(String productName) {
        ProductCard card = productNamed(productName);
        card.addToCart();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#cartModal")));
        WebElement continueShopping = driver.findElement(By.cssSelector("#cartModal button.close-modal"));
        continueShopping.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#cartModal .modal-body")));
        return this;
    }

    /** Adds the tile at the given position, then dismisses the "Added!" modal. */
    public ProductsPage addToCartAt(int index) {
        ProductCard card = productAt(index);
        card.addToCart();
        WebElement continueShopping = wait.until(
                ExpectedConditions.elementToBeClickable(By.cssSelector("#cartModal button.close-modal")));
        continueShopping.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("#cartModal .modal-body")));
        return this;
    }

    /** Clicks a sub-category in the left sidebar, e.g. panel "Women" -> "Dress". */
    public ProductsPage openSubCategory(String panel, String linkText) {
        By heading = By.cssSelector("a[href='#" + panel + "']");
        By panelBody = By.id(panel);
        WebElement panelHeading = wait.until(ExpectedConditions.elementToBeClickable(heading));
        com.ace.qa.support.Dom.scrollTo(driver, panelHeading);
        if (!driver.findElement(panelBody).isDisplayed()) {
            // The page injects its own overlays over the sidebar; a plain click can be swallowed,
            // so click through the DOM and retry once before giving up.
            com.ace.qa.support.Dom.jsClick(driver, panelHeading);
            if (!panelBecomesVisible(panelBody)) {
                com.ace.qa.support.Dom.jsClick(driver, driver.findElement(heading));
                wait.until(ExpectedConditions.visibilityOfElementLocated(panelBody));
            }
        }
        String xpath = "//div[@id='" + panel + "']//li/a[normalize-space()='" + linkText + "']";
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
        com.ace.qa.support.Dom.scrollTo(driver, link);
        link.click();
        wait.until(ExpectedConditions.urlContains("/category_products/"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(TILES));
        return this;
    }

    private boolean panelBecomesVisible(By panelBody) {
        try {
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.visibilityOfElementLocated(panelBody));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public String heading() {
        return driver.findElement(By.cssSelector(".features_items h2.title")).getText().trim();
    }
}
