package Security;

import Models.Role;
import Models.User;
public class SessionContext {
    private int userId;
    private Role role;
    public void login(User user) {
        userId = user.getId();
        role = user.getRole();
    }
    public void logout() {
        userId = 0;
        role = null;
    }
    public boolean isLoggedIn() {
        return role != null;
    }
    public int getUserId() {
        return userId;
    }
    public Role getCurrentRole() {
        return role;
    }
}
