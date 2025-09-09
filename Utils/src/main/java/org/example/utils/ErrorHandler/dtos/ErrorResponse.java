package org.example.utils.ErrorHandler.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.ZonedDateTime;

@Getter
@AllArgsConstructor
public class ErrorResponse {
    private String message;
    private int statusCode;
    private ZonedDateTime timestamp;
}
