# Execution report - revised build (revision 2)

What was actually run on this machine, what came back, and what was not run at all.
This report belongs to the revised build only. The earlier build's log was removed and
replaced by the two logs named below; nothing from the previous run is presented as
evidence for this version.

## Environment used

| Item | Value |
| --- | --- |
| Date of run | 29 December 2026 |
| OS | Ubuntu 22.04.5 LTS, x86_64, 2 vCPU, ~1 GB RAM, no display |
| User | `sandbox`, uid 1000 (ordinary user, not root) |
| Java | OpenJDK 11.0.30 (`11.0.30+7-1ubuntu1-22.04`) |
| Maven | Apache Maven 3.9.16, binary tarball from dlcdn.apache.org (no account) |
| Browser | Google Chrome 159.0.8154.58 (stable, already installed) |
| Driver | ChromeDriver 159.0.8154.112, Chrome for Testing bucket (no account) |
| Selenium | 4.27.0 (Maven Central) |
| TestNG | 7.10.2 (Maven Central) |
| Mode | Headless Chrome (`--headless=new`), window 1920x1080 |

JDK 11 and Chrome were present. Maven and Gradle were not, so Maven was fetched from its
official mirror. Maven Central and the Chrome for Testing bucket were reachable without
credentials; no account was created anywhere.

## Browser protections

The revised build passes **no sandbox-disabling flag and no wildcard debugging origin** to
Chrome. The driver's argument list is: `--headless=new`, `--disable-dev-shm-usage`,
`--disable-gpu`, `--window-size=1920,1080`, `--lang=en-US`, `--disable-notifications`.

That is verified from the browser itself, not from the source: `docs/evidence/chrome-command-line.txt`
is the "Command Line" row of `chrome://version` captured during a verification run in this
same environment. It contains neither `--no-sandbox` nor `--remote-allow-origins`. The
suite runs as uid 1000 in an isolated environment, so Chrome's sandbox stays on.

## The commands, exactly as run

```bash
# toolchain
curl -LO https://dlcdn.apache.org/maven/maven-3/3.9.16/binaries/apache-maven-3.9.16-bin.tar.gz
tar xzf apache-maven-3.9.16-bin.tar.gz

# driver
curl -LO https://storage.googleapis.com/chrome-for-testing-public/159.0.8154.112/linux64/chromedriver-linux64.zip
unzip chromedriver-linux64.zip

# default suite - Automation Exercise only
mvn -B clean test -Dwebdriver.chrome.driver=/workspace/qa/drivers/chromedriver -Dheadless=true

# optional sorting demo - second site, separate suite
mvn -B test -Dsuite.xml=testng-optional.xml -Dwebdriver.chrome.driver=/workspace/qa/drivers/chromedriver -Dheadless=true
```

## Results of the revised build

Default suite, executed here against the live site:

```
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 25.95 s
[INFO] BUILD SUCCESS
[INFO] Total time:  32.868 s
```

Log: `docs/evidence/default-run-v2.log`. All seven tests ran and passed:

- `BrowseTest.homePageShowsNavigationAndFeaturedProducts`
- `BrowseTest.catalogueListsProductsWithPrices`
- `BrowseTest.productDetailsMatchCatalogueCard`
- `BrowseTest.subCategoryNarrowsTheCatalogue`
- `CartTest.twoItemsProduceMatchingCartTotals`
- `CartTest.quantityFromProductPageIsReflectedInLineTotal`
- `CartTest.removingAnItemUpdatesTheCartTotal`

Optional suite, executed here:

```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 9.055 s
[INFO] BUILD SUCCESS
[INFO] Total time:  10.807 s
```

Log: `docs/evidence/optional-run-v2.log`. Both sorting checks passed: last name A-Z then
Z-A on the first table, and a second column that re-orders the rows without changing which
rows exist.

Screenshots in `docs/screenshots/` were captured from this revised build: the catalogue,
and a cart holding Blue Top (Rs. 500) and Men Tshirt (Rs. 400) with a displayed total on
each line.

## Scope of the cart checks

The cart page shows a total on every line and no grand total. The cart tests therefore:

- assert each displayed line total equals price x quantity,
- add up the displayed line totals themselves and compare that sum with the sum of the
  catalogue prices of the items they added,
- assert the cart holds exactly the lines that were added, and that deleting one removes
  exactly that one.

Nothing checks a displayed grand total, and nothing touches checkout. No account, no
order, no payment, no address.

## What was not executed here, and why

- **Non-headless mode.** No display on this machine, so `-Dheadless=false` was never run.
  Documented in the README, unverified here.
- **Firefox / Edge.** Not installed; the driver factory wires Chrome only.
- **CI.** No pipeline file, because nothing may be published or deployed.
- **The optional suite inside the default run.** Deliberate: the default run stays on one
  site, the sorting demo is opt-in.

Nothing inside the executed suites is disabled, ignored or marked as an expected failure.

## What the live pages taught us (fixed in this build)

1. Product names came back as `Men` or `Men  TshirtT-Shirt Sales`. The shop injects Google
   auto-annotation markup into the name cell: an anchor wrapping part of the name plus a
   badge whose text is not part of the name. `Dom.cleanText` removes the badge and keeps
   the anchor's text.
2. The catalogue filter failed because the sidebar panel starts collapsed, so the
   sub-category link was not interactable. The page object expands the panel first.
3. Deleting a cart line looked like it did nothing: the wait was satisfied by a hidden
   "cart is empty" element that is always in the DOM. The wait now checks the row count.
4. One assertion read a product's price after navigating away, which gave a stale-element
   error. The value is captured before navigating.
5. The optional site's home page markup had changed, and its host is slow to wake.
   Corrected selector, longer wait, one retry on a slow load.

## Known noise

Selenium 4.27 prints `Unable to find CDP implementation matching 159` against this Chrome
build. Harmless: the project uses no CDP features, and both runs are green.

## Site drift

Expectations are read from the page under test (the tile's name and price, the row's own
line total), not from a hard-coded price list. If the shop changes its catalogue the tests
follow it; if it changes its markup, locators break and the failure screenshots and page
source dumps in `target/screenshots/` show what changed.
