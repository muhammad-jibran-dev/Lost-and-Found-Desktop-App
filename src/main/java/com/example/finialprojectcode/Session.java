package com.example.finialprojectcode;


//import lostfound.model.User;

// Remembers which user is logged in right now.
// Everything is static, so any class can use it: Session.getCurrentUser()
public class Session {

    private static User currentUser;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    // used when the user logs out
    public static void clear() {
        currentUser = null;
    }
}
