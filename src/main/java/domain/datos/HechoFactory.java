package domain.datos;

import java.time.LocalDate;

public class HechoFactory {
    public static Hecho crearHecho(String titulo, String descripcion, String categoria, LocalDate fecha, Float lat, Float lon) {

        return new Hecho(titulo, descripcion, categoria, lat, lon, fecha);
    }
}
