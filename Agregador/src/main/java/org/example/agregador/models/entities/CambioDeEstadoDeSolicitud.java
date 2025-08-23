package org.example.agregador.models.entities;

import lombok.*;
import org.example.agregador.models.entities.Personas.Persona;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CambioDeEstadoDeSolicitud {


    private UUID id;

    private Estado estadoActual;

    private Persona administrador;

    private LocalDate fechaResolucion;

    private Solicitud solicitud;

    public CambioDeEstadoDeSolicitud(Estado estadoActual, Persona administrador, Solicitud solicitud) {
        this.estadoActual = estadoActual;
        this.fechaResolucion = LocalDate.now();
        this.administrador = administrador;
        this.solicitud = solicitud;
    }
}
