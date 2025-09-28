package org.example.utils.ErrorHandler.gloabalExceptions;

public class UnauthorizedException extends AppException {
    public UnauthorizedException(String message) {
        super("No autorizado", "Info: " + message, 401);
    }
}
