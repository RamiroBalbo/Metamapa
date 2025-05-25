package domain.datos;

import domain.persona.Administrador;
import lombok.*;

import java.time.LocalDate;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class CambioDeEstadoDeSolicitud {
    private Estado estadoActual;
    private Administrador administradorActual;
    private LocalDate fechaResolucion;
    private Solicitud solicitud;

    public void of(Estado estado, Administrador administrador, LocalDate fechaResolucion) {
        CambioDeEstadoDeSolicitud.builder().estadoActual(estado).administradorActual(administrador)
                .fechaResolucion(fechaResolucion).build();

    }
}
