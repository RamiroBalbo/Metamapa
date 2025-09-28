package org.example.utils.ErrorHandler.gloabalExceptions;

public class ConflictException extends AppException {
    public ConflictException(String message) {
        super("Conflicto con el recurso existente", "Info: " + message, 409);
    }
}
