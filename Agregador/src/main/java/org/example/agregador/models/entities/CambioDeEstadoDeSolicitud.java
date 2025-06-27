package org.example.agregador.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.agregador.models.entities.Personas.Persona;

import java.time.LocalDate;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CambioDeEstadoDeSolicitud {

    @Id
    private UUID id;

    @Enumerated(EnumType.STRING)
    private Estado estadoActual;

    @ManyToOne
    @JoinColumn(name = "administrador_id")
    private Persona administrador;

    private LocalDate fechaResolucion;

    @ManyToOne
    @JoinColumn(name = "solicitud_id")
    private Solicitud solicitud;

    public CambioDeEstadoDeSolicitud(Estado estadoActual, Persona administrador, Solicitud solicitud) {
        this.estadoActual = estadoActual;
        this.fechaResolucion = LocalDate.now();
        this.administrador = administrador;
        this.solicitud = solicitud;
    }
}
