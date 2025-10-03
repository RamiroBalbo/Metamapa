package org.example.agregador.models.entities.filtro;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import org.aspectj.weaver.ast.Or;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;

import java.util.Objects;

@Getter
@Entity
@DiscriminatorValue("FILTRO_POR_ORIGEN")
public class FiltroPorOrigen extends Filtro {
    @Column(name = "origen")
    private String origen;

    public FiltroPorOrigen(String origen) {
        super(TipoFiltro.FILTRO_POR_ORIGEN);
        this.origen = origen;
    }

    public FiltroPorOrigen() {

    }

    protected Boolean condicion(Hecho hecho) {
        return hecho.getEtiquetas() != null
                && hecho.getOrigen() != null
                && hecho.getOrigen().name().equals(this.origen);
    }
}
