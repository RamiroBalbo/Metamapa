package domain.datos;

import domain.persona.Administrador;
import lombok.*;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class CambioEstadoSolicitud {
    private Estado estadoActual;
    private Administrador administradorActual;
    private LocalDateTime fechaResolucion;

    public void of(Estado estado, Administrador administrador, LocalDateTime fechaResolucion) {
        CambioEstadoSolicitud.builder().estadoActual(estado).administradorActual(administrador)
                .fechaResolucion(fechaResolucion).build();

    }
}
