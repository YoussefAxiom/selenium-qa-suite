package com.ace.qa.ae;

import com.ace.qa.core.BaseTest;
import com.ace.qa.pages.ae.CartPage;
import com.ace.qa.pages.ae.ProductCard;
import com.ace.qa.pages.ae.ProductDetailsPage;
import com.ace.qa.pages.ae.ProductsPage;
import com.ace.qa.support.Money;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

/**
 * Cart checks against https://automationexercise.com - synthetic items only, nothing is ordered or paid.
 * The cart page shows a total per line and no grand total, so the "cart total" assertions here add up
 * the displayed line totals and compare that sum with the prices shown on the catalogue tiles.
 */
public class CartTest extends BaseTest {

    @Test(description = "Two added products appear in the cart with matching prices and matching line totals that add up")
    public void twoItemsProduceMatchingCartTotals() {
        ProductsPage products = new ProductsPage(driver).open();
        stepBackFromInterstitialAd();

        ProductCard first = products.productAt(0);
        String firstName = first.name();
        BigDecimal firstPrice = first.price();
        products.addToCartAt(0);

        ProductCard second = products.productAt(1);
        String secondName = second.name();
        BigDecimal secondPrice = second.price();
        assertNotEquals(secondName, firstName, "The first two catalogue tiles share a name; pick different tiles");
        products.addToCartAt(1);

        CartPage cart = new CartPage(driver).open();
        assertEquals(cart.lineCount(), 2, "Cart should hold exactly the two items that were added");

        CartPage.CartLine lineOne = lineNamed(cart, firstName);
        CartPage.CartLine lineTwo = lineNamed(cart, secondName);

        assertEquals(lineOne.quantity(), 1, "Quantity for '" + firstName + "' should be 1");
        assertEquals(lineTwo.quantity(), 1, "Quantity for '" + secondName + "' should be 1");

        assertEquals(lineOne.price().compareTo(firstPrice), 0,
                "Cart price for '" + firstName + "' differs from the catalogue price");
        assertEquals(lineTwo.price().compareTo(secondPrice), 0,
                "Cart price for '" + secondName + "' differs from the catalogue price");

        assertLineTotalMatchesPriceAndQuantity(lineOne);
        assertLineTotalMatchesPriceAndQuantity(lineTwo);

        BigDecimal expected = firstPrice.add(secondPrice);
        assertEquals(cart.sumOfLineTotals().compareTo(expected), 0,
                "Sum of the displayed line totals is " + Money.format(cart.sumOfLineTotals())
                        + " but the added items add up to " + Money.format(expected));
    }

    @Test(description = "A quantity chosen on the product page is reflected in the cart and in the line total")
    public void quantityFromProductPageIsReflectedInLineTotal() {
        ProductsPage products = new ProductsPage(driver).open();
        stepBackFromInterstitialAd();

        ProductCard card = products.productAt(0);
        String name = card.name();
        BigDecimal unitPrice = card.price();
        String id = card.productId();

        CartPage cart = new ProductDetailsPage(driver)
                .open(id)
                .setQuantity(3)
                .addToCart()
                .viewCart();

        assertEquals(cart.lineCount(), 1, "Cart should hold exactly one line");
        CartPage.CartLine line = lineNamed(cart, name);
        assertEquals(line.quantity(), 3, "Cart quantity should be the 3 that were chosen");

        BigDecimal expected = unitPrice.multiply(BigDecimal.valueOf(3));
        assertEquals(line.lineTotal().compareTo(expected), 0,
                "Line total is " + line.lineTotalText() + " but 3 x " + Money.format(unitPrice)
                        + " is " + Money.format(expected));
        assertEquals(cart.sumOfLineTotals().compareTo(expected), 0,
                "Sum of the displayed line totals does not match the one line");
    }

    @Test(description = "Deleting a line removes it and leaves the sum of the displayed line totals equal to the remaining line")
    public void removingAnItemUpdatesTheCartTotal() {
        ProductsPage products = new ProductsPage(driver).open();
        stepBackFromInterstitialAd();
        products.addToCartAt(0);
        products.addToCartAt(1);

        CartPage cart = new CartPage(driver).open();
        assertEquals(cart.lineCount(), 2, "Cart should hold two lines before deleting one");

        BigDecimal remainingLineTotal = cart.lines().get(1).lineTotal();
        String remainingName = cart.lines().get(1).name();

        cart.deleteFirstLine();

        assertEquals(cart.lineCount(), 1, "Cart should hold one line after deleting one of two");
        CartPage.CartLine remaining = cart.lines().get(0);
        assertEquals(remaining.name(), remainingName, "The wrong line was left in the cart");
        assertEquals(cart.sumOfLineTotals().compareTo(remainingLineTotal), 0,
                "Sum of the displayed line totals after deletion is " + Money.format(cart.sumOfLineTotals())
                        + " but the remaining line is " + Money.format(remainingLineTotal));
        assertLineTotalMatchesPriceAndQuantity(remaining);
    }

    private static CartPage.CartLine lineNamed(CartPage cart, String name) {
        return cart.lines().stream()
                .filter(l -> l.name().equalsIgnoreCase(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Cart has no line for '" + name + "'. Lines: "
                        + cart.lines().stream().map(CartPage.CartLine::name).reduce("", (a, b) -> a + " | " + b)));
    }

    private static void assertLineTotalMatchesPriceAndQuantity(CartPage.CartLine line) {
        BigDecimal expected = line.price().multiply(BigDecimal.valueOf(line.quantity()));
        assertEquals(line.lineTotal().compareTo(expected), 0,
                "Line '" + line.name() + "' total is " + line.lineTotalText()
                        + " but price x quantity is " + Money.format(expected));
        assertTrue(line.lineTotal().signum() >= 0, "Line total should not be negative");
    }
}
