package org.example.agregador.models.entities.filtro;

import lombok.Getter;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.Personas.Persona;

import java.util.Objects;

@Getter
public class FiltroPorContribuyente extends Filtro {
    private String nombre;
    private String apellido;

    public FiltroPorContribuyente(String ... args) {
        super(TipoFiltro.FILTRO_POR_CONTRIBUYENTE);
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
