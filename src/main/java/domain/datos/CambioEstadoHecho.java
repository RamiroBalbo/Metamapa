package domain.datos;

import domain.persona.Administrador;
import domain.persona.Contribuyente;
import lombok.*;

import java.time.LocalDateTime;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter

public class CambioEstadoHecho {
    private Estado estadoActual;
    private Administrador administradorActual;
    private Solicitud solicitudActual;
    private LocalDateTime fechaResolucion;
    private Contribuyente contribuyenteResp;

    public void of(Estado estado, Administrador administrador, // ojo con los parametros, ver, el of lo hice para aplicar algo visto en clase
                   Solicitud solicitud, LocalDateTime fechaResolucion, Contribuyente contribuyente) {
        CambioEstadoHecho.builder().estadoActual(estado).administradorActual(administrador).
                solicitudActual(solicitud).fechaResolucion(fechaResolucion).contribuyenteResp(contribuyente).build();

    }
}
