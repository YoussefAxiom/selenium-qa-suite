package com.ace.qa.internet;

import com.ace.qa.core.BaseTest;
import com.ace.qa.pages.internet.SortableTablesPage;
import com.ace.qa.pages.internet.TheInternetHomePage;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

/**
 * Optional suite, not part of the default run: sorting checks on https://the-internet.herokuapp.com.
 * Kept separate because the main suite stays on one site.
 */
public class SortingTest extends BaseTest {

    @Test(description = "Clicking 'Last Name' sorts the first table ascending, then descending")
    public void clickingLastNameSortsAscendingThenDescending() {
        TheInternetHomePage home = new TheInternetHomePage(driver).open();
        assertTrue(home.exampleNames().size() >= 40,
                "Expected the demo index to list its examples, found " + home.exampleNames().size());

        SortableTablesPage tables = home.openSortableTables();
        assertEquals(tables.headers("table1").get(0), "Last Name", "Unexpected first column header");

        List<String> initial = tables.column("table1", 0);
        assertEquals(initial.size(), 4, "Expected four data rows in table1, found " + initial.size());

        List<String> expectedAscending = new ArrayList<>(initial);
        expectedAscending.sort(String.CASE_INSENSITIVE_ORDER);
        assertNotEquals(initial, expectedAscending, "Precondition: the table does not start sorted by last name");

        tables.clickHeader("table1", "Last Name");
        assertEquals(tables.column("table1", 0), expectedAscending, "First click did not sort last names A-Z");
        assertEquals(tables.rowCount("table1"), 4, "Sorting changed the number of rows");

        List<String> expectedDescending = new ArrayList<>(expectedAscending);
        Collections.reverse(expectedDescending);
        tables.clickHeader("table1", "Last Name");
        assertEquals(tables.column("table1", 0), expectedDescending, "Second click did not sort last names Z-A");
        assertEquals(tables.rowCount("table1"), 4, "Sorting changed the number of rows");
    }

    @Test(description = "Sorting by another column keeps the same rows and actually re-orders them")
    public void sortingByDueKeepsTheSameRowsAndReordersThem() {
        SortableTablesPage tables = new SortableTablesPage(driver).open();

        List<String> before = tables.column("table1", 0);
        tables.clickHeader("table1", "Due");
        List<String> after = tables.column("table1", 0);

        assertEquals(after.size(), before.size(), "Row count changed after sorting by Due");
        List<String> sortedBefore = new ArrayList<>(before);
        List<String> sortedAfter = new ArrayList<>(after);
        Collections.sort(sortedBefore);
        Collections.sort(sortedAfter);
        assertEquals(sortedAfter, sortedBefore, "Sorting by Due changed which rows are shown");
        assertNotEquals(after, before, "Clicking the Due header did not re-order the rows");
    }
}
