package org.example.utils.ErrorHandler.gloabalExceptions;

public class CreateException extends AppException {
    public CreateException(String message) {
        super("El recurso no se ha podido crear", "Info: ", 400);
    }
}
