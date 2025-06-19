package org.example.utils.ErrorHandler.gloabalExceptions;

import lombok.Getter;

@Getter
public class AppException extends RuntimeException {
    private final int statusCode;
    private final String error;

    public AppException(String error, String message, int statusCode) {
        super(message);
        this.error = error;
        this.statusCode = statusCode;
    }
}