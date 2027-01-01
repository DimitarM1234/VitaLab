package Security;

import Exceptions.AuthException;
import Models.Role;
public class AccessGuard {
    private final SessionContext session;
    public AccessGuard(SessionContext session) {
        this.session = session;
    }
    public void requireLoggedIn() throws AuthException {
        if (!session.isLoggedIn()) {
            throw new AuthException("Първо влезте в системата.");
        }
    }
    public void requireAdmin() throws AuthException {
        requireLoggedIn();
        if (session.getCurrentRole() != Role.ADMINISTRATOR) {
            throw new AuthException("Само администратор има право за това действие.");
        }
    }
    public void requireStaff() throws AuthException {
        requireLoggedIn();
        if (session.getCurrentRole() == Role.PATIENT) {
            throw new AuthException("Нямате права за това действие.");
        }
    }
    public void requireOwnerOrStaff(Integer ownerUserId) throws AuthException {
        requireLoggedIn();
        if (session.getCurrentRole() == Role.PATIENT
                && (ownerUserId == null || session.getUserId() != ownerUserId)) {
            throw new AuthException("Нямате достъп до чужди данни.");
        }
    }
}
