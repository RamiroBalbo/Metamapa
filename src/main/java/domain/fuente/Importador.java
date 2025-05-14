package domain.fuente;

import domain.datos.Hecho;

import java.util.List;

public interface Importador {
    public List<Hecho> importarHechos();
}
