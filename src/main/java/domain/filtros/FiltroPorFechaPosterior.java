package domain.filtros;

import domain.datos.Hecho;
import domain.persona.Visualizador;

import java.time.LocalDate;
import java.util.List;

public class FiltroPorFechaPosterior extends Filtro {
    private LocalDate fecha;

    public FiltroPorFechaPosterior(LocalDate fecha) {
        this.fecha = fecha;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos
                .stream()
                .filter(
                        hecho -> hecho.getFecha().isAfter(this.fecha)
                )
                .toList();
    }
}
