package domain.filtro.FIltrosDeColecciones;

import domain.datos.Hecho;
import domain.filtro.FiltrosUtils.Filtro;
import domain.filtro.FuenteDeHechos;

import java.util.List;

public class FuenteEnMemoria implements FuenteDeHechos {
    private List<Hecho> hechos;
    //ACA PARA MI DEBERIAMOS PEDIRLE A LA COLECCION QUE TE PASE SUS HECHOS PORQUE EN ESTE TIPO
    //DE FILTRO ES PARA QUE EL VISUALIZADOR PUEDA FILTRAR DE UNA COLECCION, ENTONCES LA COLECCION TIENE Q DARTE
    // LOS HECHOS

    public FuenteEnMemoria(List<Hecho> hechos) {
        this.hechos = hechos;
    }

    @Override
    public List<Hecho> obtenerHechosFiltrados(List<Filtro> filtros) {
        List<Hecho> filtrados = hechos;
        for (Filtro filtro : filtros) {
            filtrados = filtro.aplicarFiltro(filtrados);
        }
        return filtrados;
    }
}
