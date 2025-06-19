package org.example.utils.ErrorHandler.gloabalExceptions;

public class CreationException extends AppException {
    public CreationException(String message) {
        super("El recurso no se ha podido crear", "Info: ", 400);
    }
}
