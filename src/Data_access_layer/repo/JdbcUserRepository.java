package Data_access_layer.repo;

import Exceptions.ValidationException;
import Models.Role;
import Models.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcUserRepository implements UserRepository {
    @Override
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            return readUser(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при търсене по име.", e);
        }
    }

    @Override
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return readUser(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при търсене по номер.", e);
        }
    }

    private User readUser(PreparedStatement statement) throws SQLException {
        try (ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                return null;
            }
            return new User(
                    result.getInt("id"),
                    result.getString("username"),
                    result.getString("password_hash"),
                    result.getString("password_salt"),
                    Role.valueOf(result.getString("role")),
                    result.getBoolean("active")
            );
        } catch (ValidationException | IllegalArgumentException e) {
            throw new IllegalStateException("Невалидни данни за потребител.", e);
        }
    }

    @Override
    public void updatePassword(int userId, String hash, String salt) {
        String sql = "UPDATE users SET password_hash = ?, password_salt = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, hash);
            statement.setString(2, salt);
            statement.setInt(3, userId);
            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Потребителят не е намерен.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при смяна на паролата.", e);
        }
    }
}
