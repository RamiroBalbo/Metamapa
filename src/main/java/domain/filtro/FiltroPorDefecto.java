package domain.filtro;

import domain.datos.Hecho;

import java.util.List;

public class FiltroPorDefecto extends Filtro {

    protected boolean condicion(Hecho hecho){
        return true;
    }
}
