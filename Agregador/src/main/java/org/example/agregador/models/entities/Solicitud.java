package org.example.agregador.models.entities;

import lombok.Getter;
import lombok.Setter;
import org.example.agregador.models.entities.Personas.Contribuyente;

import java.time.LocalDate;
import java.util.UUID;


@Setter
@Getter

public class Solicitud {
    private Hecho hecho;
    private String descripcion;
    private Estado estado;
    private Contribuyente contribuyente;
    private LocalDate fechaResolucion;
    private CambioDeEstadoDeSolicitud registroDeCambio;
    private UUID solicitudId;

    public Solicitud(Hecho hecho, String descripcion, Contribuyente contribuyente) {
        this.hecho = hecho;
        this.descripcion = descripcion;
        this.contribuyente = contribuyente;
        this.solicitudId = UUID.randomUUID();
        this.estado = Estado.Pendiente;
    }
}