package org.example.orquestador.exceptions;

import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;

@ResponseStatus(HttpStatus.PRECONDITION_REQUIRED)
public class DebeCambiarPasswordException extends RuntimeException {
  public DebeCambiarPasswordException(String mensaje) {
    super(mensaje);
  }
}