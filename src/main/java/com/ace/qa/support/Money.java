package com.ace.qa.support;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns the price strings the site prints ("Rs. 500") into numbers we can add up. */
public final class Money {

    private static final Pattern AMOUNT = Pattern.compile("([0-9]+(?:\\.[0-9]+)?)");

    private Money() {
    }

    public static BigDecimal parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("price text is null");
        }
        Matcher m = AMOUNT.matcher(text.replace(",", ""));
        if (!m.find()) {
            throw new IllegalArgumentException("no number in price text: " + text);
        }
        return new BigDecimal(m.group(1));
    }

    public static String format(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    public static boolean same(BigDecimal a, BigDecimal b) {
        return a.compareTo(b) == 0;
    }
}
