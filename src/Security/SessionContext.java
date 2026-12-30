package Security;

import Models.Role;
import Models.User;
public class SessionContext {
    private static User currentUser;
    public static void login(User user) {
        currentUser = user;
    }
    public static void logout() {
        currentUser = null;
    }
    public static User getCurrentUser() {
        return currentUser;
    }
    public static boolean isLoggedIn() {
        if (currentUser == null) {
            return false;
        }
        return true;
    }
    public static Role getCurrentRole() {
        if (currentUser == null) {
            return null;
        }
        return currentUser.getRole();
    }
}