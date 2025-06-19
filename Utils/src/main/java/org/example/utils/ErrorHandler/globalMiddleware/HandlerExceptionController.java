package org.example.utils.ErrorHandler.globalMiddleware;

import org.example.utils.ErrorHandler.dtos.ErrorResponse;
import org.example.utils.ErrorHandler.gloabalExceptions.AppException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDate;

@ControllerAdvice
public class HandlerExceptionController {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), ex.getStatusCode(), LocalDate.now());
        return ResponseEntity.status(ex.getStatusCode()).body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
        ErrorResponse error = new ErrorResponse("Algo salió mal", 500, LocalDate.now());
        return ResponseEntity.status(500).body(error);
    }
}
