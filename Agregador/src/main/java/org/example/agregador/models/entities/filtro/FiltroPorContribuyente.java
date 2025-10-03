package org.example.agregador.models.entities.filtro;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;
import org.example.agregador.models.entities.Personas.Persona;

import java.util.Objects;

@Getter
@Entity
@DiscriminatorValue("FILTRO_POR_CONTRIBUYENTE")
public class FiltroPorContribuyente extends Filtro {

    @Column(name = "nombre_contribuyente")
    private String nombre;
    @Column(name = "apellido_contribuyente")
    private String apellido;

    public FiltroPorContribuyente(String ... args) {
        super(TipoFiltro.FILTRO_POR_CONTRIBUYENTE);
        this.nombre = args[0];
        this.apellido = args[1];
    }

    public FiltroPorContribuyente() {

    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getOrigen() == Origen.contribuyente
                && hecho.getContribuyente() != null
                && Objects.equals(hecho.getContribuyente().getNombre(), this.nombre)
                && Objects.equals(hecho.getContribuyente().getApellido(), this.apellido);
    }
}
