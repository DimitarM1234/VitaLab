package Security;

import Exceptions.ValidationException;
import java.security.MessageDigest;
public class PasswordHasher {
    private static int minPasswordLength = 8;
    private static int saltCounter = 1;
    public static void validatePasswordStrength(String rawPassword) throws ValidationException {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new ValidationException("Паролата не може да бъде празна.");
        }
        if (rawPassword.length() < minPasswordLength) {
            throw new ValidationException("Паролата трябва да съдържа поне " + minPasswordLength + " символа.");
        }
    }
    public static String hashPassword(String rawPassword) throws ValidationException {
        validatePasswordStrength(rawPassword);
        String salt = "s" + saltCounter;
        saltCounter++;
        String hash = sha256Text(salt + ":" + rawPassword);
        return salt + ":" + hash;
    }
    public static boolean verifyPassword(String rawPassword, String storedHash) {
        if (rawPassword == null || storedHash == null || storedHash.isBlank()) {
            return false;
        }
        int colonIndex = storedHash.indexOf(":");
        if (colonIndex <= 0) {
            return false;
        }
        String salt = storedHash.substring(0, colonIndex);
        String expectedHash = storedHash.substring(colonIndex + 1);
        String actualHash = sha256Text(salt + ":" + rawPassword);
        if (actualHash == null) {
            return false;
        }
        return expectedHash.equals(actualHash);
    }
    private static String sha256Text(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(text.getBytes());
            String result = "";
            for (int i = 0; i < bytes.length; i++) {
                int value = bytes[i] & 255;
                String hex = Integer.toHexString(value);
                if (hex.length() == 1) {
                    result = result + "0";
                }
                result = result + hex;
            }
            return result;
        } catch (Exception e) {
            return null;
        }
    }
}