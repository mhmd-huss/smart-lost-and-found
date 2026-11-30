
package com.smartlostfound.app;

import com.smartlostfound.model.User;
import com.smartlostfound.model.enums.UserRole;

public class AppSession {

    private static User currentUser;

    private AppSession() {
        // Prevent creating instances of this class.
    }

    public static void setCurrentUser(User user) {

        if (user == null || user.getId() <= 0 || !user.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot create a session for an invalid user."
            );
        }

        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null
                && currentUser.getRole() == UserRole.ADMIN;
    }

    public static void logout() {
        currentUser = null;
    }
}
