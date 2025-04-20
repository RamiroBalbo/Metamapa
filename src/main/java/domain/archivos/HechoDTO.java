package domain.archivos;

import domain.datos.Origen;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Setter
@Getter
public class HechoDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private float lat;
    private float lon;
    private LocalDate fecha;
}
