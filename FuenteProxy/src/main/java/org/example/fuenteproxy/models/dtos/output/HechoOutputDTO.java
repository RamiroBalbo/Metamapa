package org.example.fuenteproxy.models.dtos.output;

import lombok.*;

import java.time.ZonedDateTime; import java.time.ZoneId;

@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HechoOutputDTO {
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private ZonedDateTime fechaDeAcontecimiento;
    private ZonedDateTime fechaDeCarga;
}
