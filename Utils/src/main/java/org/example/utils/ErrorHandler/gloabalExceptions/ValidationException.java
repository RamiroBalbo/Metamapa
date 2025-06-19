package org.example.utils.ErrorHandler.gloabalExceptions;

public class ValidationException extends AppException {
    public ValidationException(String message) {
        super("Datos de validación inválidos", "Info: " + message, 400);
    }
}
