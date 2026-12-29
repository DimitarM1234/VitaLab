package Exceptions;

public class LabSystemException extends Exception {
    public LabSystemException(String message) {
        super(message);
    }
    public LabSystemException(String message, Throwable cause) {
        super(message, cause);
    }
}