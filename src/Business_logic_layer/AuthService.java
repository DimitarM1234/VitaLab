package Business_logic_layer;

import Data_access_layer.repo.UserRepository;
import Exceptions.AuthException;
import Exceptions.EntityNotFoundException;
import Exceptions.ValidationException;
import Models.Role;
import Models.User;
import Security.AccessGuard;
import Security.PasswordHasher;
import Security.SessionContext;
import java.time.LocalDateTime;
import java.util.HashMap;
public class AuthService {
    private UserRepository users;
    private SessionContext session = new SessionContext();
    private AccessGuard guard = new AccessGuard(session);
    private HashMap<Integer, Integer> failedAttempts = new HashMap<>();
    private HashMap<Integer, LocalDateTime> blockedUntil = new HashMap<>();
    public AuthService(UserRepository users) {
        this.users = users;
    }
    public AccessGuard getAccessGuard() {
        return guard;
    }
    public void register(String username, String password) throws ValidationException {
        if (username == null || username.trim().length() < 3 || username.trim().length() > 50) {
            throw new ValidationException("Потребителското име трябва да е между 3 и 50 символа.");
        }
        username = username.trim();
        if (users.findByUsername(username) != null) {
            throw new ValidationException("Потребителското име е заето.");
        }
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(password, salt);
        User user = new User(0, username, hash, salt, Role.PATIENT, true);
        users.add(user);
    }
    public void changeRole(int id, Role role) throws AuthException, EntityNotFoundException, ValidationException {
        checkAccount(id);
        if (role == null) {
            throw new ValidationException("Изберете роля.");
        }
        users.updateRole(id, role);
    }
    public void deactivateUser(int id) throws AuthException, EntityNotFoundException {
        checkAccount(id);
        users.deactivate(id);
    }
    private void checkAccount(int id) throws AuthException, EntityNotFoundException {
        guard.requireAdmin();
        if (session.getUserId() == id) {
            throw new AuthException("Не можете да променяте собствената си роля или да деактивирате профила си.");
        }
        if (users.findById(id) == null) {
            throw new EntityNotFoundException("Потребителят не е намерен.");
        }
    }
    public Role login(String username, String password) throws AuthException, ValidationException {
        if (session.isLoggedIn()) {
            throw new AuthException("Първо излезте от текущия профил.");
        }
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new ValidationException("Въведете потребителско име и парола.");
        }

        User user = users.findByUsername(username.trim());
        if (user == null || !user.isActive() || user.getRole() == null) {
            throw new AuthException("Невалидно потребителско име или парола.");
        }
        int id = user.getId();
        checkBlocked(id);
        if (!PasswordHasher.verifyPassword(password, user.getPasswordHash(), user.getPasswordSalt())) {
            recordFailedAttempt(id);
            throw new AuthException("Невалидно потребителско име или парола.");
        }
        failedAttempts.remove(id);
        session.login(user);
        return user.getRole();
    }
    public void logout() {
        session.logout();
    }
    public void changePassword(int userId, String oldPassword, String newPassword)
            throws AuthException, ValidationException, EntityNotFoundException {
        guard.requireLoggedIn();
        boolean ownAccount = session.getUserId() == userId;
        if (!ownAccount) {
            guard.requireAdmin();
        }
        User user = users.findById(userId);
        if (user == null) {
            throw new EntityNotFoundException("Потребителят не е намерен.");
        }
        if (ownAccount && !PasswordHasher.verifyPassword(oldPassword,
                user.getPasswordHash(), user.getPasswordSalt())) {
            throw new AuthException("Старата парола е грешна.");
        }
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(newPassword, salt);
        users.updatePassword(userId, hash, salt);
    }
    private void checkBlocked(int id) throws AuthException {
        LocalDateTime until = blockedUntil.get(id);
        if (until != null && LocalDateTime.now().isBefore(until)) {
            throw new AuthException("Твърде много грешни опити. Опитайте по-късно.");
        }
        blockedUntil.remove(id);
    }
    private void recordFailedAttempt(int id) {
        int count = failedAttempts.getOrDefault(id, 0) + 1;
        if (count >= 5) {
            blockedUntil.put(id, LocalDateTime.now().plusMinutes(1));
            failedAttempts.remove(id);
        } else {
            failedAttempts.put(id, count);
        }
    }
}
