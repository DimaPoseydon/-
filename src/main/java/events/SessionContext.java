package events;

import model.User;
import model.Role;

public final class SessionContext {

    private static User currentUser;

    private SessionContext() { }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.role() == Role.ADMIN;
    }

    public static void clear() {
        currentUser = null;
    }
}