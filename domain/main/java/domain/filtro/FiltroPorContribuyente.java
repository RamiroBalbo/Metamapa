package domain.filtro;

import domain.datos.Hecho;
import domain.datos.Origen;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class FiltroPorContribuyente extends Filtro {
    private String nombre;
    private String apellido;
    private Integer edad;

    public FiltroPorContribuyente(String ... args) {
        this.nombre = args[0];
        this.apellido = args[1];
        this.edad = Integer.parseInt(args[2]);
    }

    @Override
    protected Boolean condicion(Hecho hecho) { //Me huele un poco este, pero no se como emprolijarlo
        return hecho.getOrigen() == Origen.contribuyente
                && hecho.getContribuyente() != null
                && Objects.equals(hecho.getContribuyente().getNombre(), this.nombre)
                && Objects.equals(hecho.getContribuyente().getApellido(), this.apellido)
                && Objects.equals(hecho.getContribuyente().edad(), this.edad);
    }
}
