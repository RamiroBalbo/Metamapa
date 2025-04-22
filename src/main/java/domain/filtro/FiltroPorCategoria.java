package domain.filtro;

import domain.datos.Hecho;

import java.util.List;

public class FiltroPorCategoria extends Filtro {
    private String categoria;

    public FiltroPorCategoria(String categoria) {
        this.categoria = categoria;
    }

    @Override
    protected boolean condicion(Hecho hecho) {
        String hechoCategoria = hecho.getCategoria();
        return hechoCategoria != null && hechoCategoria.equalsIgnoreCase(categoria);
    }
}
