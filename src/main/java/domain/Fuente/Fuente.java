package domain.Fuente;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import lombok.Getter;

import java.util.List;

public interface Fuente {
    public List<Hecho> importarHechos();
}
