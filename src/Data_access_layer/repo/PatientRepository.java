package Data_access_layer.repo;

import Exceptions.ValidationException;
import Models.Patient;
import java.sql.*;
import java.util.ArrayList;
public class PatientRepository {
    public void add(Patient patient) {
        String sql = "INSERT INTO patients (user_id, full_name, egn, phone, email, birth_date) " + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setPatientData(statement, patient);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    patient.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при добавяне на пациент.", e);
        }
    }
    public Patient findById(int id) {
        String sql = "SELECT * FROM patients WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return readPatient(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при търсене на пациент.", e);
        }
    }
    public Patient findByUserId(int userId) {
        String sql = "SELECT * FROM patients WHERE user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            return readPatient(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при търсене по профил.", e);
        }
    }
    public Patient findByEgn(String egn) {
        String sql = "SELECT * FROM patients WHERE egn = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, egn);
            return readPatient(statement);
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при търсене по ЕГН.", e);
        }
    }
    public ArrayList<Patient> findByName(String name) {
        String sql = "SELECT * FROM patients WHERE LOCATE(LOWER(?), LOWER(full_name)) > 0 ORDER BY full_name";
        ArrayList<Patient> patients = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    patients.add(createPatient(result));
                }
            }
            return patients;
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при търсене по име.", e);
        }
    }
    private Patient readPatient(PreparedStatement statement) throws SQLException {
        try (ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                return null;
            }
            return createPatient(result);
        }
    }
    private Patient createPatient(ResultSet result) throws SQLException {
        try {
            return new Patient(
                    result.getInt("id"),
                    result.getObject("user_id", Integer.class),
                    result.getString("full_name"),
                    result.getString("egn"),
                    result.getString("phone"),
                    result.getString("email"),
                    result.getDate("birth_date").toLocalDate()
            );
        } catch (ValidationException e) {
            throw new IllegalStateException("Невалидни данни за пациент.", e);
        }
    }
    public boolean update(Patient patient) {
        String sql = "UPDATE patients SET user_id = ?, full_name = ?, egn = ?, " + "phone = ?, email = ?, birth_date = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setPatientData(statement, patient);
            statement.setInt(7, patient.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при редакция на пациент.", e);
        }
    }
    private void setPatientData(PreparedStatement statement, Patient patient) throws SQLException {
        statement.setObject(1, patient.getUserId(), Types.INTEGER);
        statement.setString(2, patient.getFullName());
        statement.setString(3, patient.getEgn());
        statement.setString(4, patient.getPhone());
        statement.setString(5, patient.getEmail());
        statement.setDate(6, Date.valueOf(patient.getBirthDate()));
    }
    public boolean delete(int id) {
        String sql = "DELETE FROM patients WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при изтриване на пациент.", e);
        }
    }
}
