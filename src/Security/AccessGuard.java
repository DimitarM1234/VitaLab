package Security;

import Exceptions.AuthException;
import Models.Role;
import Models.User;
public class AccessGuard {
    public static void requireLoggedIn() throws AuthException {
        if (SessionContext.isLoggedIn() == false) {
            throw new AuthException("Трябва да сте влезли в системата.");
        }
    }
    public static void requireAdmin() throws AuthException {
        requireLoggedIn();
        Role role = SessionContext.getCurrentRole();
        if (role != Role.ADMINISTRATOR) {
            throw new AuthException("Само администратор има право за това действие.");
        }
    }
    public static void requireStaff() throws AuthException {
        requireLoggedIn();
        Role role = SessionContext.getCurrentRole();
        if (role != Role.ADMINISTRATOR && role != Role.LABORATORY_TECHNICIAN) {
            throw new AuthException("Нямате права за това действие.");
        }
    }
    public static void requireOwnerOrStaff(int ownerUserId) throws AuthException {
        requireLoggedIn();
        User user = SessionContext.getCurrentUser();
        Role role = user.getRole();
        if (role == Role.ADMINISTRATOR || role == Role.LABORATORY_TECHNICIAN) {
            return;
        }
        if (user.getId() != ownerUserId) {
            throw new AuthException("Нямате достъп до чужди данни.");
        }
    }
}