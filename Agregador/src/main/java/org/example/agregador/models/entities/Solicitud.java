package org.example.agregador.models.entities;

import lombok.Getter;
import lombok.Setter;
import org.example.agregador.models.entities.Personas.Contribuyente;

import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.ExecutionException;


@Setter
@Getter

public class Solicitud {
    private static final int MAX_CARACTERES_DESCRIPCION = 500;

    private Hecho hecho;
    private String descripcion;
    private Estado estado;
    private Contribuyente contribuyente;
    private LocalDate fechaResolucion;
    private CambioDeEstadoDeSolicitud registroDeCambio;
    private UUID solicitudId;

    public Boolean descripccionValida() throws Exception {
        if (descripcion.length() > MAX_CARACTERES_DESCRIPCION) {
            throw new Exception("Descripccion Invalida");
        }

        return true;
    }

    public Solicitud(Hecho hecho, String descripcion, Contribuyente contribuyente) {
        this.hecho = hecho;
        this.descripcion = descripcion;
        this.contribuyente = contribuyente;
        this.solicitudId = UUID.randomUUID();
        this.estado = Estado.Pendiente;
    }
}