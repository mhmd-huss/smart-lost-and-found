
package com.smartlostfound.database;

public class DatabaseConfig {

    private static final String URL =
            System.getenv().getOrDefault(
                    "SMART_LOST_FOUND_DB_URL",
                    "jdbc:mysql://localhost:3306/smart_lost_found"
            );

    private static final String USERNAME =
            System.getenv("SMART_LOST_FOUND_DB_USERNAME");

    private static final String PASSWORD =
            System.getenv("SMART_LOST_FOUND_DB_PASSWORD");

    public static String getUrl() {
        return URL;
    }

    public static String getUsername() {
        return requireValue(USERNAME, "SMART_LOST_FOUND_DB_USERNAME");
    }

    public static String getPassword() {
        return requireValue(PASSWORD, "SMART_LOST_FOUND_DB_PASSWORD");
    }

    private static String requireValue(String value, String variable) {

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Missing environment variable: " + variable
            );
        }

        return value;
    }
}
