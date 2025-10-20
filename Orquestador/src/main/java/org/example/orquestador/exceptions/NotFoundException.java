package org.example.orquestador.exceptions;

public class NotFoundException extends RuntimeException{

    public NotFoundException(String entidad,String s) {
        super("No se ha encontrado " + entidad + " de id " + s);
    }
}
