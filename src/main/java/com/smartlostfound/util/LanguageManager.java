package com.smartlostfound.util;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public final class LanguageManager {

    private static final String BUNDLE_NAME =
            "com.smartlostfound.i18n.messages";

    private static Locale currentLocale = Locale.ENGLISH;
    private static ResourceBundle bundle =
            ResourceBundle.getBundle(BUNDLE_NAME, currentLocale);

    private LanguageManager() {
    }

    public static void setLanguage(String language) {

        if (language == null || language.isBlank()) {
            language = "en";
        }

        currentLocale = Locale.forLanguageTag(language);

        bundle = ResourceBundle.getBundle(
                BUNDLE_NAME,
                currentLocale
        );
    }

    public static String get(String key) {

        try {
            return bundle.getString(key);
        } catch (MissingResourceException e) {
            return key;
        }
    }

    public static String getCurrentLanguage() {
        return currentLocale.getLanguage();
    }

    public static boolean isArabic() {
        return "ar".equals(getCurrentLanguage());
    }
}