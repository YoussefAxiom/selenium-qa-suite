package com.ace.qa.ae;

import com.ace.qa.core.BaseTest;
import com.ace.qa.pages.ae.HomePage;
import com.ace.qa.pages.ae.ProductCard;
import com.ace.qa.pages.ae.ProductDetailsPage;
import com.ace.qa.pages.ae.ProductsPage;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Browsing checks against https://automationexercise.com - public pages only, no account. */
public class BrowseTest extends BaseTest {

    @Test(description = "Home page loads with the expected title, navigation and a populated product grid")
    public void homePageShowsNavigationAndFeaturedProducts() {
        HomePage home = new HomePage(driver).open();
        stepBackFromInterstitialAd();

        assertTrue(home.title().startsWith("Automation Exercise"),
                "Unexpected page title: " + home.title());

        List<String> nav = home.navigationLabels();
        assertTrue(hasLabel(nav, "Home"), "Navigation is missing 'Home'. Found: " + nav);
        assertTrue(hasLabel(nav, "Products"), "Navigation is missing 'Products'. Found: " + nav);
        assertTrue(hasLabel(nav, "Cart"), "Navigation is missing 'Cart'. Found: " + nav);

        List<ProductCard> featured = home.featuredProducts();
        assertTrue(featured.size() >= 6, "Expected at least 6 featured products, found " + featured.size());
        for (ProductCard card : featured) {
            assertTrue(!card.name().isEmpty(), "A featured product has no name");
            assertTrue(card.priceText().startsWith("Rs."),
                    "Price is not printed as a rupee amount: " + card.priceText());
            card.price(); // throws if the price is not a number
        }
    }

    @Test(description = "The catalogue lists products, each with a name, a numeric price and an add-to-cart control")
    public void catalogueListsProductsWithPrices() {
        ProductsPage products = new ProductsPage(driver).open();
        stepBackFromInterstitialAd();

        List<ProductCard> all = products.products();
        assertTrue(all.size() >= 30, "Expected at least 30 products in the catalogue, found " + all.size());

        for (ProductCard card : all) {
            assertTrue(!card.name().isEmpty(), "A catalogue tile has no product name");
            BigDecimal price = card.price();
            assertTrue(price.signum() > 0, "Product '" + card.name() + "' has a non-positive price: " + price);
            assertTrue(card.productId() != null && !card.productId().isEmpty(),
                    "Product '" + card.name() + "' has no data-product-id on its add-to-cart control");
        }
    }

    @Test(description = "Opening a product shows the same name and price as its catalogue tile")
    public void productDetailsMatchCatalogueCard() {
        ProductsPage products = new ProductsPage(driver).open();
        stepBackFromInterstitialAd();

        ProductCard card = products.productAt(0);
        String name = card.name();
        String priceText = card.priceText();
        BigDecimal cataloguePrice = card.price();
        String id = card.productId();

        ProductDetailsPage details = new ProductDetailsPage(driver).open(id);
        stepBackFromInterstitialAd();
        assertEquals(details.name(), name, "Detail page name differs from the catalogue tile");
        assertEquals(details.priceText(), priceText, "Detail page price differs from the catalogue tile");
        assertEquals(details.price().compareTo(cataloguePrice), 0, "Detail page price value differs");
    }

    @Test(description = "A sidebar sub-category shows a non-empty subset of the full catalogue")
    public void subCategoryNarrowsTheCatalogue() {
        ProductsPage products = new ProductsPage(driver).open();
        stepBackFromInterstitialAd();
        List<String> everything = products.productNames();

        products.openSubCategory("Women", "Dress");
        stepBackFromInterstitialAd();

        List<String> filtered = products.productNames();
        assertTrue(!filtered.isEmpty(), "The 'Women > Dress' category page shows no products");
        assertTrue(filtered.size() < everything.size(),
                "Category page was expected to be narrower than the full catalogue, but it has "
                        + filtered.size() + " products versus " + everything.size());

        List<String> outsideTheCatalogue = filtered.stream()
                .filter(n -> !everything.contains(n))
                .collect(Collectors.toList());
        assertTrue(outsideTheCatalogue.isEmpty(),
                "Category page shows products that are not in the full catalogue: " + outsideTheCatalogue);

        assertTrue(products.heading().toLowerCase().contains("dress"),
                "Category page heading does not name the category: " + products.heading());
    }

    private static boolean hasLabel(List<String> labels, String wanted) {
        return labels.stream().anyMatch(l -> l.equalsIgnoreCase(wanted) || l.toLowerCase().contains(wanted.toLowerCase()));
    }
}
