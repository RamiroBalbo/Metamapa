package org.example.utils.ErrorHandler.globalMiddleware;

import org.example.utils.ErrorHandler.dtos.ErrorResponse;
import org.example.utils.ErrorHandler.gloabalExceptions.AppException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.ZonedDateTime; import java.time.ZoneId;

@ControllerAdvice
public class HandlerExceptionController {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException ex) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), ex.getStatusCode(), ZonedDateTime.now(ZoneId.of("UTC")));
        return ResponseEntity.status(ex.getStatusCode()).body(error);
    }
}
