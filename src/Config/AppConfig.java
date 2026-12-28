package Config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class AppConfig {
    private static String DEFAULT_CONFIG_PATH = "config/config.properties";
    private static String LOCAL_CONFIG_PATH = "config/local.properties";

    private Properties properties = new Properties();

    public AppConfig() {
        loadProperties(DEFAULT_CONFIG_PATH);
        if (Files.exists(Path.of(LOCAL_CONFIG_PATH))) {
            loadProperties(LOCAL_CONFIG_PATH);
        }
    }

    private void loadProperties(String filePath) {
        try {
            InputStream input = new FileInputStream(filePath);
            properties.load(input);
            input.close();
        } catch (IOException e) {
            throw new IllegalStateException("Грешка при зареждане на конфигурация: " + filePath, e);
        }
    }

    public String getLabName() {
        return properties.getProperty("lab.name", "VitaLab");
    }

    public String getPdfOutputDir() {
        return properties.getProperty("pdf.output.dir", "exports");
    }

    public String getDbUrl() {
        String envUrl = System.getenv("VITALAB_DB_URL");
        if (envUrl != null && !envUrl.isBlank()) {
            return envUrl;
        }
        return properties.getProperty("db.url");
    }

    public String getDbUser() {
        String envUser = System.getenv("VITALAB_DB_USER");
        if (envUser != null && !envUser.isBlank()) {
            return envUser;
        }
        return properties.getProperty("db.user", "");
    }

    public String getDbPassword() {
        String envPassword = System.getenv("VITALAB_DB_PASSWORD");
        if (envPassword != null && !envPassword.isBlank()) {
            return envPassword;
        }
        return properties.getProperty("db.password", "");
    }

    public int getPasswordMinLength() {
        return Integer.parseInt(properties.getProperty("security.password.minLength", "8"));
    }

    public String getHashAlgorithm() {
        return properties.getProperty("security.hash.algorithm", "PBKDF2WithHmacSHA256");
    }

    public int getHashIterations() {
        return Integer.parseInt(properties.getProperty("security.hash.iterations", "65536"));
    }

    public int getHashKeyLength() {
        return Integer.parseInt(properties.getProperty("security.hash.keyLength", "256"));
    }
}
