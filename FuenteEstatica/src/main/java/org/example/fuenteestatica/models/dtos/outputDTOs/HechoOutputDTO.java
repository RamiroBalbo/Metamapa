package org.example.fuenteestatica.models.dtos.outputDTOs;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Getter
@Setter
@Data
public class HechoOutputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private ZonedDateTime fecha;
}
