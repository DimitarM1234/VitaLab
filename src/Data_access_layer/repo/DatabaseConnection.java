package Data_access_layer.repo;

import Config.AppConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final AppConfig config = new AppConfig();

    public static Connection getConnection() throws SQLException {
        String url = config.getDbUrl();
        String user = config.getDbUser();
        String password = config.getDbPassword();

        return DriverManager.getConnection(url, user, password);
    }
}
