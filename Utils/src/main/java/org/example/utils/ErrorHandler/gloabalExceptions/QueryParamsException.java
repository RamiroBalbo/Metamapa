package org.example.utils.ErrorHandler.gloabalExceptions;

public class QueryParamsException extends AppException {
    public QueryParamsException(String message) {
        super("QueryParams inválidos", "Info: " + message, 400);
    }
}