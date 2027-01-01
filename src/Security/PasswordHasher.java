package Security;

import Config.AppConfig;
import Exceptions.ValidationException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
public class PasswordHasher {
    private static final AppConfig config = new AppConfig();
    public static void validatePasswordStrength(String password) throws ValidationException {
        if (password == null || password.isBlank() || password.length() < config.getPasswordMinLength()) {
            throw new ValidationException("Паролата трябва да съдържа поне "
                    + config.getPasswordMinLength() + " символа.");
        }
    }
    public static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }
    public static String hashPassword(String password, String salt) throws ValidationException {
        validatePasswordStrength(password);
        return Base64.getEncoder().encodeToString(calculateHash(password, salt));
    }
    public static boolean verifyPassword(String password, String hash, String salt) {
        if (password == null || hash == null || salt == null || salt.isBlank()) {
            return false;
        }
        try {
            byte[] expected = Base64.getDecoder().decode(hash);
            return MessageDigest.isEqual(expected, calculateHash(password, salt));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    private static byte[] calculateHash(String password, String salt) {
        byte[] saltBytes = Base64.getDecoder().decode(salt);
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), saltBytes,
                config.getHashIterations(), config.getHashKeyLength());
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(config.getHashAlgorithm());
            return factory.generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Грешка при хеширане на паролата.", e);
        } finally {
            spec.clearPassword();
        }
    }
}
