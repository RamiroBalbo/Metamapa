package org.example.utils.ErrorHandler.gloabalExceptions;

public class AlreadyExistsException extends AppException {
    public AlreadyExistsException(String message) {
        super("El recurso ya existe", "Info: " + message, 409);
    }
}