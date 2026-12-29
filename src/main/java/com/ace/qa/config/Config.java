package com.ace.qa.config;

/** Central place for every knob the suite reads. Override any value with -Dkey=value. */
public final class Config {

    private Config() {
    }

    private static String get(String key, String fallback) {
        String value = System.getProperty(key);
        return (value == null || value.trim().isEmpty()) ? fallback : value.trim();
    }

    private static long getLong(String key, long fallback) {
        try {
            return Long.parseLong(get(key, String.valueOf(fallback)));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static boolean getBool(String key, boolean fallback) {
        return Boolean.parseBoolean(get(key, String.valueOf(fallback)));
    }

    /** Automation Exercise: the site that expressly invites automation practice. */
    public static String aeBaseUrl() {
        return get("ae.baseUrl", "https://automationexercise.com");
    }

    /** The Internet: optional, separately scoped suite only. */
    public static String internetBaseUrl() {
        return get("internet.baseUrl", "https://the-internet.herokuapp.com");
    }

    public static String browser() {
        return get("browser", "chrome");
    }

    public static boolean headless() {
        return getBool("headless", true);
    }

    public static long timeoutSeconds() {
        return getLong("timeout.seconds", 20);
    }

    public static String screenshotDir() {
        return get("screenshot.dir", "target/screenshots");
    }
}
