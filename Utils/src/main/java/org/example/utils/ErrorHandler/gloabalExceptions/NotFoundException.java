package org.example.utils.ErrorHandler.gloabalExceptions;

public class NotFoundException extends AppException {
    public NotFoundException(String message) {
        super("Recurso no encontrado", "Info: " + message, 404);
    }
}