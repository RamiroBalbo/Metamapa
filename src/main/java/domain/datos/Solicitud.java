package domain.datos;

import domain.persona.Contribuyente;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;


@Setter
@Getter

public class Solicitud {
    private UUID hechoId;
    private String descripcion;
    private Estado estado;
    private Contribuyente contribuyente;
    private LocalDate fechaResolucion;
    private CambioDeEstadoDeSolicitud registroDeCambio;

    public Solicitud(UUID hechoId,String descripcion, Estado estadoAct,Contribuyente contribuyente) {
        this.hechoId = hechoId;
        this.descripcion = descripcion;
        this.estado = estadoAct;
        this.contribuyente = contribuyente;
    }
}