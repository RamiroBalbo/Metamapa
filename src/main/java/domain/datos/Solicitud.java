package domain.datos;

import lombok.Getter;
import lombok.Setter;


@Setter
@Getter

public class Solicitud {
    private Hecho hecho;
    private String descripcion;
    private Estado estado;

    public Solicitud(Hecho unHecho,String descripcion, Estado estadoAct) {
        this.hecho = unHecho;
        this.descripcion = descripcion;
        this.estado = estadoAct;
    }
}