package domain.filtro;

import domain.datos.Hecho;

import java.util.List;

public class FiltroPorTitulo extends Filtro {
    private String titulo;

    public FiltroPorTitulo(String titulo) {
        this.titulo = titulo;
    }

    @Override
    protected boolean condicion(Hecho hecho) {
        return hecho.getTitulo().equalsIgnoreCase(this.titulo);
    }
}
