package org.example.agregador.models.entities.filtro;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import org.example.agregador.models.entities.Hecho;

import java.util.List;

@Getter
@Entity
@DiscriminatorValue("FILTRO_POR_ETIQUETA")
public class FiltroPorEtiqueta extends Filtro {
    @Column(name = "etiqueta")
    private String etiqueta;

    public FiltroPorEtiqueta(String etiqueta) {
        super(TipoFiltro.FILTRO_POR_ETIQUETA);
        this.etiqueta = etiqueta;
    }

    public FiltroPorEtiqueta() {

    }

    protected Boolean condicion(Hecho hecho) {
        return hecho.getEtiquetas() != null && hecho.getEtiquetas().contains(this.etiqueta);
    }
}
