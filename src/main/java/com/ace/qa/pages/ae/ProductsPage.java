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
            dismissAdVignette();
            com.ace.qa.support.Dom.jsClick(driver, panelHeading);
            if (!panelBecomesVisible(panelBody)) {
                dismissAdVignette();
                com.ace.qa.support.Dom.jsClick(driver, driver.findElement(heading));
                wait.until(ExpectedConditions.visibilityOfElementLocated(panelBody));
            }
        }
        String xpath = "//div[@id='" + panel + "']//li/a[normalize-space()='" + linkText + "']";
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(xpath)));
        com.ace.qa.support.Dom.scrollTo(driver, link);
        // The sidebar link is covered by the same ad overlay, so clear it and dispatch through the DOM.
        dismissAdVignette();
        com.ace.qa.support.Dom.jsClick(driver, link);
        wait.until(ExpectedConditions.urlContains("/category_products/"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(TILES));
        return this;
    }

    /**
     * The practice site shows a Google AdSense vignette interstitial over the page. While it is up it
     * takes the click and leaves "#google_vignette" in the URL, so close it and remove it before we
     * interact with the page. It is a no-op when no overlay is present.
     */
    private void dismissAdVignette() {
        ((JavascriptExecutor) driver).executeScript(
                "var vw = window.innerWidth, vh = window.innerHeight;"
                + "var overlay = document.getElementById('google_vignette');"
                + "if (!overlay) {"
                + "  var frames = document.querySelectorAll('iframe');"
                + "  for (var i = 0; i < frames.length; i++) {"
                + "    var box = frames[i].getBoundingClientRect();"
                + "    var style = window.getComputedStyle(frames[i]);"
                + "    if (style.position === 'fixed' && box.width >= vw * 0.8 && box.height >= vh * 0.8) {"
                + "      overlay = frames[i];"
                + "      break;"
                + "    }"
                + "  }"
                + "}"
                + "if (overlay) {"
                + "  var closer = overlay.querySelector('[aria-label*=lose], [id*=dismiss], [class*=dismiss], [id*=close], [class*=close]');"
                + "  if (closer) { try { closer.click(); } catch (e) { } }"
                + "  var root = overlay.closest('#google_vignette') || overlay;"
                + "  if (root && root.parentNode) { root.parentNode.removeChild(root); }"
                + "  if (location.hash === '#google_vignette') {"
                + "    history.replaceState(null, '', location.pathname + location.search);"
                + "  }"
                + "}");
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
