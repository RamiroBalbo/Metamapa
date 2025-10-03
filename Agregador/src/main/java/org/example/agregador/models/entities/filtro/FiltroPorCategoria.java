package org.example.agregador.models.entities.filtro;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Hecho;

@Getter
@Entity
@DiscriminatorValue("FILTRO_POR_CATEGORIA")
public class FiltroPorCategoria extends Filtro {

    @Column(name = "categoria", nullable = false)
    private String categoria;

    public FiltroPorCategoria(String categoria) {
        super(TipoFiltro.FILTRO_POR_CATEGORIA);
        this.categoria = categoria;
    }

    public FiltroPorCategoria() {

    }


    @Override
    protected Boolean condicion(Hecho hecho) {
        if (hecho.getCategoria() == null) {
            return false;
        }
        String hechoCategoria = hecho.getCategoria().getNombre();
        return hechoCategoria != null && hechoCategoria.equalsIgnoreCase(categoria);
    }
}
