//package Entrega1.Escenario2;
//
//import domain.datos.Hecho;
//import domain.filtro.Filtro;
//import domain.filtro.FiltroPorCategoria;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.DisplayName;
//import org.junit.jupiter.api.Test;
//
//import java.util.List;
//
//public class TestEntrega2 extends SetUpEntrega2 {
//
//    @Test
//    @DisplayName("Se pueden importar hechos desde una fuente CSV")
//    public void TestDeImportacionCSV () {
//
//        Filtro filtrocat = new FiltroPorCategoria("Ráfagas de más de 100 km/h");
//
//        visualizador.agregarFiltro(filtrocat);
//        List<Hecho> hechoObtenido = visualizador.obtenerHechosFiltrados(coleccion);
//
//        Hecho hechoExtraido = null;
//        if (!hechoObtenido.isEmpty()) {
//            hechoExtraido = hechoObtenido.get(0);
//        }
//
//
//        Assertions.assertEquals(hechoDeComparacion.getTitulo(), hechoExtraido.getTitulo());
//        Assertions.assertEquals(hechoDeComparacion.getDescripcion(), hechoExtraido.getDescripcion());
//        Assertions.assertEquals(hechoDeComparacion.getCategoria(), hechoExtraido.getCategoria());
//        Assertions.assertEquals(hechoDeComparacion.getLat(), hechoExtraido.getLat(),0.0001);
//        Assertions.assertEquals(hechoDeComparacion.getLon(), hechoExtraido.getLon(),0.0001);
//        Assertions.assertEquals(hechoDeComparacion.getFecha(), hechoExtraido.getFecha());
//
//
//    }
//}
