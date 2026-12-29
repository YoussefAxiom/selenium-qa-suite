# Functional QA Suite - Java, Selenium, TestNG

A small, private functional test project that drives a real browser against a public
practice shop, checks what a shopper can actually see and do, and proves it with a real
test run.

Published as a repository: <https://github.com/YoussefAxiom/selenium-qa-suite>. The suite runs in CI on every push, and the latest result is in [docs/results/results-report.png](docs/results/results-report.png).

- **Target:** <https://automationexercise.com/> - a shop whose owner states on the home
  page that QA engineers may use it for automation practice. The exact wording and the
  URL are in [AUTHORIZATION.md](AUTHORIZATION.md).
- **Toolchain:** Java 11, Selenium 4.27.0, TestNG 7.10.2, Maven, Chrome/ChromeDriver.
- **Scope:** ordinary functional checks on public pages, synthetic data only.

![Surefire report: 7 tests, 7 passed, 0 failed](docs/results/results-report.png)

## What the tests check

| Test | What it proves |
| --- | --- |
| `BrowseTest.homePageShowsNavigationAndFeaturedProducts` | The shop loads, the menu carries Home / Products / Cart, and the product grid renders with a name and a rupee price on every tile |
| `BrowseTest.catalogueListsProductsWithPrices` | The catalogue lists at least 30 products, each with a name, a positive numeric price and an add-to-cart control carrying a product id |
| `BrowseTest.productDetailsMatchCatalogueCard` | Opening a product shows the same name and the same price as the tile it came from |
| `BrowseTest.subCategoryNarrowsTheCatalogue` | The sidebar filter really filters: the category page is non-empty, narrower than the full catalogue, and contains only products that also exist in the full catalogue |
| `CartTest.twoItemsProduceMatchingCartTotals` | Two added items appear in the cart with the catalogue prices and quantity 1 each; every displayed line total equals price x quantity, and the test's own sum of those displayed line totals equals the sum of the catalogue prices it added |
| `CartTest.quantityFromProductPageIsReflectedInLineTotal` | A quantity of 3 chosen on the product page reaches the cart, the displayed line total becomes 3 x unit price, and the sum of displayed line totals equals it |
| `CartTest.removingAnItemUpdatesTheCartTotal` | Deleting a line removes exactly that line, and the sum of the remaining displayed line totals equals that remaining line |

The cart page shows a total on each line and no grand total, so nothing here checks a
grand total, and nothing goes near checkout. The cart checks add up the displayed line
totals and compare that sum with the prices the catalogue showed for the same items.

The cart is anonymous: the site keeps it in the browser session, so every test starts
from an empty cart with a fresh browser. No account, no checkout, no payment.

## Optional second suite (not part of the default run)

`testng-optional.xml` holds two sorting checks against
<https://the-internet.herokuapp.com/tables> (clicking a column header really re-orders the
rows). It is kept separate on purpose: the default run stays on one site. Its own
permission wording is in [AUTHORIZATION.md](AUTHORIZATION.md).

```bash
mvn test -Dsuite.xml=testng-optional.xml
```

## Requirements

- JDK 11 or newer (`java -version`)
- Maven 3.8+ (`mvn -v`)
- Google Chrome installed
- Internet access for Maven dependencies, and for the driver

ChromeDriver: if `chromedriver` is on your `PATH`, nothing else is needed. Otherwise pass
`-Dwebdriver.chrome.driver=/absolute/path/to/chromedriver`. Selenium 4 can also fetch a
matching driver itself when the property is absent.

## Run it

```bash
# 1. get the dependencies and run everything (headless Chrome by default)
mvn clean test

# 2. if you keep your own chromedriver
mvn clean test -Dwebdriver.chrome.driver=/absolute/path/to/chromedriver

# 3. watch it in a real window instead of headless
mvn clean test -Dheadless=false

# 4. the optional sorting demo on the second site
mvn test -Dsuite.xml=testng-optional.xml
```

A green run ends with `Tests run: 7, Failures: 0, Errors: 0, Skipped: 0` and
`BUILD SUCCESS`. Reports land in `target/surefire-reports/`; a failing test also saves a
screenshot and the page source under `target/screenshots/`.

## Settings you can override

| Property | Default | Meaning |
| --- | --- | --- |
| `-Dheadless` | `true` | Run Chrome without a visible window |
| `-Dbrowser` | `chrome` | Only Chrome is wired up |
| `-Dae.baseUrl` | `https://automationexercise.com` | Main target |
| `-Dinternet.baseUrl` | `https://the-internet.herokuapp.com` | Optional target |
| `-Dtimeout.seconds` | `20` | Explicit-wait timeout |
| `-Dscreenshot.dir` | `target/screenshots` | Where failure screenshots go |

## Project layout

```
pom.xml                     Maven build, Selenium + TestNG
testng.xml                  default suite: Automation Exercise only
testng-optional.xml         optional suite: sorting on the second site
AUTHORIZATION.md            who allowed this, with the exact wording and URL
EXECUTION-REPORT.md         what actually ran here, with the real result
docs/screenshots/           screenshots captured during the recorded run
docs/evidence/              the recorded Maven output
src/main/java/com/ace/qa/
  config/Config.java        every knob in one place
  core/DriverFactory.java   one Chrome session per test
  core/BaseTest.java        setup, teardown, waits
  core/TestListener.java    screenshot + page source on failure
  pages/ae/                 page objects for the main target
  pages/internet/           page objects for the optional target
  support/                  price parsing, text cleaning, clicks
src/test/java/com/ace/qa/
  ae/BrowseTest.java        browsing and filtering
  ae/CartTest.java          cart lines and totals
  internet/SortingTest.java optional sorting checks
```

## Notes from building it

- The shop injects Google auto-annotation markup into product names (an anchor wrapping
  part of the name, plus a small badge). `Dom.cleanText` removes the badge and keeps the
  name, so the same product reads identically on the tile and in the cart.
- The cart table only renders after its script fills it, so the page objects wait on the
  table and on row counts rather than on fixed sleeps.
- Prices are parsed from the printed text (`Rs. 500`) into `BigDecimal` before any
  arithmetic, so the totals are compared as numbers, not strings.
- Browser protections stay on. The driver passes no sandbox-disabling flag and no
  wildcard debugging origin; the suite runs as an ordinary user (uid 1000) in an isolated
  environment. `docs/evidence/chrome-command-line.txt` is the browser's own command line
  from a verification run and shows neither flag present.
- Selenium 4.27 logs a CDP version warning against very new Chrome builds. It is noise:
  this project does not use CDP features.

## Licence and use

Private work. Not published, not deployed, no repository created.

## Interview question

**What separates a UI suite you can trust from one that fails randomly, and where does this suite spend its effort?**

Three things: one target site so a red build has one cause, assertions on relations instead of magic numbers (a line total must equal price times quantity, a sub-category page must be a strict subset of the full catalogue), and a fresh browser per test so no cart state leaks between tests. The effort goes into the assertions, not the clicking: a test that only proves a page loaded proves nothing a smoke check would not.
