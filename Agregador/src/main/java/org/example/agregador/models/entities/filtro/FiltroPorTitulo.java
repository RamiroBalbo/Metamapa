package org.example.agregador.models.entities.filtro;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import org.example.agregador.models.entities.Hecho;

@Getter
@Entity
@DiscriminatorValue("FILTRO_POR_FECHAS_DE_TITULO")
public class FiltroPorTitulo extends Filtro {
    @Column(name = "titulo")
    private String titulo;

    public FiltroPorTitulo(String titulo) {
        super(TipoFiltro.FILTRO_POR_TITULO);
        this.titulo = titulo;
    }

    public FiltroPorTitulo() {

    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return hecho.getTitulo().equalsIgnoreCase(this.titulo);
    }
}
