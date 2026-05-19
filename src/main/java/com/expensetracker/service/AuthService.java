package com.expensetracker.service;

import com.expensetracker.model.User;

/**
 * Global runtime session state layer.
 * Tracks the currently authenticated user throughout the application lifecycle.
 * This is a stateless singleton — no instantiation needed.
 */
public class AuthService {

    private static User currentUser = null;

    // Prevent instantiation
    private AuthService() {}

    /**
     * Called on successful login — sets the global session user.
     */
    public static void login(User user) {
        currentUser = user;
    }

    /**
     * Called on logout — clears all session state.
     */
    public static void logout() {
        currentUser = null;
    }

    /**
     * @return true if a user session is currently active.
     */
    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * @return the currently logged-in User object.
     */
    public static User getCurrentUser() {
        return currentUser;
    }

    /**
     * @return the ID of the current user (shorthand for scoped queries).
     */
    public static int getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : -1;
    }

    /**
     * Refreshes the session user object (e.g., after a budget update).
     */
    public static void refreshUser(User updatedUser) {
        if (currentUser != null && updatedUser.getId() == currentUser.getId()) {
            currentUser = updatedUser;
        }
    }
}
