package domain.filtros;

import domain.datos.Hecho;
import domain.persona.Visualizador;

import java.time.LocalDate;
import java.util.List;

public class FiltroPorFechaDeCarga extends Filtro{
    private LocalDate fecha;

    public FiltroPorFechaDeCarga(LocalDate fecha) {
        this.fecha = fecha;
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        return hechos
                .stream()
                .filter(
                        hecho -> hecho.getFechaDeCarga().equals(this.fecha)
                )
                .toList();
    }
}
