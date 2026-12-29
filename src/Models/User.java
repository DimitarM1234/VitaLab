package Models;
import Exceptions.ValidationException;

public class User {
    private int id;
    private String username;
    private String passwordHash;
    private String passwordSalt;
    private Role role;
    private boolean active = true;

    public User() {
    }
    public User(int id, String username, String passwordHash, String passwordSalt,
                Role role, boolean active) throws ValidationException {
        this.id = id;
        setUsername(username);
        setPasswordHash(passwordHash);
        setPasswordSalt(passwordSalt);
        setRole(role);
        this.active = active;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) throws ValidationException {
        if (username == null || username.trim().length() < 3) {
            throw new ValidationException("Потребителското име трябва да е поне 3 символа.");
        }
        this.username = username.trim();
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash) throws ValidationException {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new ValidationException("Липсва хеш на паролата.");
        }
        this.passwordHash = passwordHash;
    }
    public String getPasswordSalt() {
        return passwordSalt;
    }
    public void setPasswordSalt(String passwordSalt) throws ValidationException {
        if (passwordSalt == null || passwordSalt.isBlank()) {
            throw new ValidationException("Липсва salt за паролата.");
        }
        this.passwordSalt = passwordSalt;
    }
    public Role getRole() {
        return role;
    }
    public void setRole(Role role) throws ValidationException {
        if (role == null) {
            throw new ValidationException("Ролята е задължителна.");
        }
        this.role = role;
    }
    public boolean isActive() {
        return active;
    }
    public void setActive(boolean active) {
        this.active = active;
    }
}
