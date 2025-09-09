package org.example.agregador.models.entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.agregador.models.entities.Personas.Persona;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "CambioDeEstadoDeSolicitud")
public class CambioDeEstadoDeSolicitud {

    //TODO:REVISAR SI LA ID SE SETEA EN SERVICE
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(name = "EstadoActual", nullable = false)
    @Enumerated(EnumType.STRING)
    private Estado estadoActual;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrador_id", nullable = false)
    private Persona administrador;

    @Column(name = "FechaResolucion", nullable = true)
    private ZonedDateTime fechaResolucion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private Solicitud solicitud;

    public CambioDeEstadoDeSolicitud(Estado estadoActual, Persona administrador, Solicitud solicitud) {
        this.estadoActual = estadoActual;
        this.fechaResolucion = ZonedDateTime.now(ZoneId.of("UTC"));
        this.administrador = administrador;
        this.solicitud = solicitud;
    }
}
