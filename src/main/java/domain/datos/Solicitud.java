package domain.datos;

import domain.persona.Contribuyente;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


@Setter
@Getter

public class Solicitud {
    private Hecho hecho;
    private String descripcion;
    private LocalDateTime fechaDeResolucion;
    private Estado estado;
    private Contribuyente contribuyente;

    public Solicitud(Hecho unHecho,String descripcion, Estado estadoAct,Contribuyente contribuyente) {
        this.hecho = unHecho;
        this.descripcion = descripcion;
        this.estado = estadoAct;
        this.contribuyente = contribuyente;
    }
}