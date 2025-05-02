package domain.datos;

import domain.persona.Contribuyente;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;


@Setter
@Getter

public class Solicitud {
    private Hecho hecho;
    private String descripcion;
    private Estado estado;
    private Contribuyente contribuyente;
    private LocalDate fechaResolucion;
    private CambioEstadoSolicitud registroDeCambio;

    public Solicitud(Hecho unHecho,String descripcion, Estado estadoAct,Contribuyente contribuyente) {
        this.hecho = unHecho;
        this.descripcion = descripcion;
        this.estado = estadoAct;
        this.contribuyente = contribuyente;
    }
}