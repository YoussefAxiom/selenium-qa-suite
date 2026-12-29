package com.ace.qa.support;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Small helpers that keep text readable and clicks reliable on a page that injects its own markup. */
public final class Dom {

    private Dom() {
    }

    /**
     * Visible text of an element, ignoring the labels the page injects inside it
     * (Google's auto-annotation badges) and normalising whitespace. The annotation
     * anchor itself is kept: it wraps real product-name text.
     */
    public static String cleanText(WebDriver driver, WebElement element) {
        Object raw = ((JavascriptExecutor) driver).executeScript(
                "var copy = arguments[0].cloneNode(true);"
                        + "copy.querySelectorAll('.google-anno-skip, .google-anno-sc, script, style').forEach(function(n){n.remove();});"
                        + "return copy.textContent;",
                element);
        return normalize(raw == null ? "" : raw.toString());
    }

    public static String normalize(String text) {
        return text.replace('\u00a0', ' ')
                .replaceAll("[\\p{Cntrl}]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }

    /** Clicks even when an overlay or an ad frame sits on top of the element. */
    public static void jsClick(WebDriver driver, WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", element);
    }

    public static void scrollTo(WebDriver driver, WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }
}
