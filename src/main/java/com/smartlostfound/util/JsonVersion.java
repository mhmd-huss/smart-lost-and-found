
package com.smartlostfound.util;

public final class JsonVersion {

    public static final int CURRENT_VERSION = 1;

    private JsonVersion() {
    }

    public static boolean isSupported(int version) {
        return version == CURRENT_VERSION;
    }

    public static String getVersionLabel() {
        return "v" + CURRENT_VERSION;
    }
}
