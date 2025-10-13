package org.example.orquestador.exceptions;

public class UsuarioAlreadyExistsException extends RuntimeException {
    public UsuarioAlreadyExistsException(String message) {
        super("El usuario " + message + " ya existe");
    }
}
