package org.example.agregador.models.entities.filtro;

import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;

import java.util.Objects;

public class FiltroPorContribuyente extends Filtro {
    private String nombre;
    private String apellido;

    public FiltroPorContribuyente(String ... args) {
        this.nombre = args[0];
        this.apellido = args[1];
    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getOrigen() == Origen.contribuyente
                && hecho.getContribuyente() != null
                && Objects.equals(hecho.getContribuyente().getNombre(), this.nombre)
                && Objects.equals(hecho.getContribuyente().getApellido(), this.apellido);
    }
}
