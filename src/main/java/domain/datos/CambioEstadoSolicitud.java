package domain.datos;

import domain.persona.Administrador;
import lombok.*;

import java.time.LocalDate;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class CambioEstadoSolicitud {
    private Estado estadoActual;
    private Administrador administradorActual;
    private LocalDate fechaResolucion;
    private Solicitud solicitud;

    public void of(Estado estado, Administrador administrador, LocalDate fechaResolucion) {
        CambioEstadoSolicitud.builder().estadoActual(estado).administradorActual(administrador)
                .fechaResolucion(fechaResolucion).build();

    }
}
