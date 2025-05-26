package org.example.agregador.models.entities;


import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter

public class CambioDeEstadoDeSolicitud {
    private Estado estadoActual;
    private UUID administradorId;
    private LocalDate fechaResolucion;
    private Solicitud solicitud;
    private UUID cambioId;

    public CambioDeEstadoDeSolicitud(Estado estadoActual, LocalDate fechaResolucion, UUID administradorId, Solicitud solicitud, UUID cambioId) {
        this.estadoActual = estadoActual;
        this.fechaResolucion = LocalDate.now();
        this.administradorId = administradorId;
        this.solicitud = solicitud;
        this.cambioId = UUID.randomUUID();
    }
}
