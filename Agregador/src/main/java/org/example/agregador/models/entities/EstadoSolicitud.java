package org.example.agregador.models.entities;

import domain.datos.Estado;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class EstadoSolicitud {
    private Estado estadoActual;
    private UUID administradorId;
    private LocalDate fechaResolucion;
    private UUID solicitudId;

    public void of(Estado estado, UUID administradorId, LocalDate fechaResolucion) {
        EstadoSolicitud.builder().estadoActual(estado).administradorId(administradorId)
                .fechaResolucion(fechaResolucion).build();

    }
}
