package domain.filtro;

import domain.datos.Hecho;
import domain.filtro.FiltrosUtils.Filtro;

import java.util.List;

//public interface FuenteDeHechos {
//    List<Hecho> obtenerHechosFiltrados(RequisitoBusqueda requisito);
//}
public interface FuenteDeHechos {
    List<Hecho> obtenerHechosFiltrados(List<Filtro> filtros);
}