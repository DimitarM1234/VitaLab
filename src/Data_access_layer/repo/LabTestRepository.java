package Data_access_layer.repo;

import Exceptions.ValidationException;
import Models.*;
import java.sql.*;
import java.util.ArrayList;
public class LabTestRepository {
    public LabTest findById(int id) {
        String sql = "SELECT * FROM lab_tests WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return readTest(result);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при търсене на изследване.", e);
        }
    }
    public ArrayList<LabTest> findAll() {
        ArrayList<LabTest> tests = new ArrayList<>();
        String sql = "SELECT * FROM lab_tests ORDER BY id";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                tests.add(readTest(result));
            }
            return tests;
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при зареждане на изследванията.", e);
        }
    }
    private LabTest readTest(ResultSet result) throws SQLException {
        int id = result.getInt("id");
        String code = result.getString("code");
        String name = result.getString("name");
        String category = result.getString("category");
        double price = result.getDouble("price");
        String unit = result.getString("unit");
        Double min = result.getObject("ref_min", Double.class);
        Double max = result.getObject("ref_max", Double.class);
        boolean active = result.getBoolean("active");

        try {
            if (category.equals("HEMATOLOGY")) {
                return new HematologyTest(id, code, name, price, unit, min, max, active,
                        result.getBoolean("fasting_required"));
            }
            if (category.equals("BIOCHEMISTRY")) {
                return new BiochemistryTest(id, code, name, price, unit, min, max, active,
                        result.getInt("fasting_hours"));
            }
            if (category.equals("MICROBIOLOGY")) {
                return new MicrobiologyTest(id, code, name, price, unit, min, max, active,
                        result.getString("specimen_type"), result.getInt("incubation_days"));
            }
            throw new IllegalStateException("Непозната категория: " + category);
        } catch (ValidationException e) {
            throw new IllegalStateException("Невалидни данни за изследване " + code, e);
        }
    }
    public void add(LabTest test) {
        String sql = "INSERT INTO lab_tests (code, name, unit, ref_min, ref_max, price, active, " + "category, fasting_required, fasting_hours, specimen_type, incubation_days) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setTestData(statement, test);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    test.setId(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при добавяне на изследване.", e);
        }
    }
    public boolean update(LabTest test) {
        String sql = "UPDATE lab_tests SET code = ?, name = ?, unit = ?, ref_min = ?, ref_max = ?, " + "price = ?, active = ?, category = ?, fasting_required = ?, fasting_hours = ?, " + "specimen_type = ?, incubation_days = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setTestData(statement, test);
            statement.setInt(13, test.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при редакция на изследване.", e);
        }
    }
    private void setTestData(PreparedStatement statement, LabTest test) throws SQLException {
        statement.setString(1, test.getCode());
        statement.setString(2, test.getName());
        statement.setString(3, test.getUnit());
        statement.setObject(4, test.getMinReference());
        statement.setObject(5, test.getMaxReference());
        statement.setDouble(6, test.getPrice());
        statement.setBoolean(7, test.isActive());
        statement.setNull(9, Types.BOOLEAN);
        statement.setNull(10, Types.INTEGER);
        statement.setNull(11, Types.VARCHAR);
        statement.setNull(12, Types.INTEGER);

        if (test instanceof HematologyTest hematology) {
            statement.setString(8, "HEMATOLOGY");
            statement.setBoolean(9, hematology.isFastingRequired());
        } else if (test instanceof BiochemistryTest biochemistry) {
            statement.setString(8, "BIOCHEMISTRY");
            statement.setInt(10, biochemistry.getFastingHours());
        } else if (test instanceof MicrobiologyTest microbiology) {
            statement.setString(8, "MICROBIOLOGY");
            statement.setString(11, microbiology.getSpecimenType());
            statement.setInt(12, microbiology.getIncubationDays());
        } else {
            throw new IllegalArgumentException("Непознат вид изследване.");
        }
    }
    public boolean delete(int id) {
        String sql = "DELETE FROM lab_tests WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Грешка при изтриване на изследване.", e);
        }
    }
}
