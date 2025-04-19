package domain.archivos;

import domain.datos.Origen;
import domain.datos.Ubicacion;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class HechoDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private int lat;
    private int lon;
    private LocalDate fecha;
    private Origen origen;
}
