package org.example.agregador.models.entities.spam;

import java.io.IOException;

public interface ISpamDetector {
    public void init() throws Exception;
    public boolean esSpam(String descripcion) throws Exception;
    public void agregarSolicitudSpam(String descripcion) throws IOException;
    public void entrenarModelo() throws Exception;
}
