package domain.datos;

import lombok.Getter;
import lombok.Setter;


@Setter
@Getter

public class Solicitud {
    private Hecho hecho;
    private String descripcion;
    private String estado;

    public Solicitud(Hecho unHecho,String descripcion, String estadoAct) {
        this.hecho = unHecho;
        this.descripcion = descripcion;
        this.estado = estadoAct;
    }
}
// TODO: Cambiar aca tambien por el enum estado