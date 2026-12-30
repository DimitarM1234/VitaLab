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
public class AuthService {
    private UserRepository userRepository;
    private int failedAttempts;
    private String lastFailedUsername;
    private int maxFailedAttempts = 5;
    public AuthService() {
    }
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    public User login(String username, String password) throws AuthException, ValidationException {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new ValidationException("Въведете потребителско име и парола.");
        }
        if (userRepository == null) {
            throw new AuthException("Липсва връзка към потребителите.");
        }
        User user = userRepository.findByUsername(username);
        if (user == null) {
            recordFailedAttempt(username);
            throw new AuthException("Невалидно потребителско име или парола.");
        }
        if (failedAttempts >= maxFailedAttempts && username.equals(lastFailedUsername)) {
            throw new AuthException("Превишен брой неуспешни опити за вход.");
        }
        boolean ok = PasswordHasher.verifyPassword(password, user.getPasswordHash());
        if (ok == false) {
            recordFailedAttempt(username);
            throw new AuthException("Невалидно потребителско име или парола.");
        }
        failedAttempts = 0;
        lastFailedUsername = null;
        SessionContext.login(user);
        return user;
    }
    public void logout() {
        SessionContext.logout();
    }
    public void changePassword(int userId, String oldPassword, String newPassword)
            throws AuthException, ValidationException, EntityNotFoundException {
        AccessGuard.requireLoggedIn();
        User current = SessionContext.getCurrentUser();
        if (current.getId() != userId && current.getRole() != Role.ADMINISTRATOR) {
            throw new AuthException("Нямате право да сменяте паролата на друг потребител.");
        }
        if (userRepository == null) {
            throw new AuthException("Липсва връзка към потребителите.");
        }
        User target = userRepository.findById(userId);
        if (target == null) {
            throw new EntityNotFoundException("Потребителят не е намерен.");
        }
        if (current.getId() == userId) {
            boolean oldOk = PasswordHasher.verifyPassword(oldPassword, target.getPasswordHash());
            if (oldOk == false) {
                throw new AuthException("Старата парола е грешна.");
            }
        }
        String newHash = PasswordHasher.hashPassword(newPassword);
        target.setPasswordHash(newHash);
        userRepository.updatePassword(userId, newHash);
    }
    private void recordFailedAttempt(String username) {
        if (username.equals(lastFailedUsername) == false) {
            lastFailedUsername = username;
            failedAttempts = 0;
        }
        failedAttempts++;
    }
}