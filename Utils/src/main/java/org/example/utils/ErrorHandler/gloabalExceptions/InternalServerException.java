package org.example.utils.ErrorHandler.gloabalExceptions;

public class InternalServerException extends AppException {
    public InternalServerException(String message) {
        super("Error interno", message, 500);
    }
}