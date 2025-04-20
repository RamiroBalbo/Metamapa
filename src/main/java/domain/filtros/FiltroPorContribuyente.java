package domain.filtros;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.datos.Origen;
import domain.persona.Visualizador;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static domain.datos.Origen.contribuyente;

public class FiltroPorContribuyente extends Filtro {
    private String nombre;
    private String apellido;
    private Integer edad;

    public FiltroPorContribuyente(String ... args) {
        this.nombre = args[0];
        this.apellido = args[1];
        this.edad = Integer.parseInt(args[2]);
    }

    public List<Hecho> aplicarFiltro(List<Hecho> hechos) {
        Stream<Hecho> hechosDeContribuyentes = hechos
                .stream()
                .filter(
                        hecho -> hecho.getOrigen() == Origen.contribuyente
                );

        return hechosDeContribuyentes
                .filter(
                        hecho ->
                        Objects.equals(hecho.getContribuyente().getNombre(), this.nombre)
                                && Objects.equals(hecho.getContribuyente().getApellido(), this.apellido)
                                && Objects.equals(hecho.getContribuyente().edad(), this.edad)
                )
                .toList();
    }
}
