package org.example.agregador.models.entities;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CambioDeEstadoDeSolicitud {

    @Id
    private UUID cambioId;

    @Enumerated(EnumType.STRING)
    private Estado estadoActual;

    private UUID administradorId;

    private LocalDate fechaResolucion;

    @ManyToOne
    @JoinColumn(name = "solicitud_id")
    private Solicitud solicitud;

    public CambioDeEstadoDeSolicitud(Estado estadoActual, UUID administradorId, Solicitud solicitud) {
        this.cambioId = UUID.randomUUID();
        this.estadoActual = estadoActual;
        this.fechaResolucion = LocalDate.now();
        this.administradorId = administradorId;
        this.solicitud = solicitud;
    }
}
