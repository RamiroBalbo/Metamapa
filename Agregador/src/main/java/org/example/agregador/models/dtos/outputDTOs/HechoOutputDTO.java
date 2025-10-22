package org.example.agregador.models.dtos.outputDTOs;

import lombok.*;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Origen;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;

@Data
@Setter
@AllArgsConstructor
@Builder
@NoArgsConstructor
public class HechoOutputDTO {
    private UUID id;
    private String titulo;
    private String descripcion;
    private CategoriaOutputDTO categoria;
    private ZonedDateTime fechaDelAcontecimiento;
    private ZonedDateTime fechaDeCarga;
    private Double lat;
    private Double lon;
    private String ciudad;
    private String municipio;
    private String provincia;
    private String calle;
    private Integer altura;
    private Origen origen;
    private String filePath;

    public static HechoOutputDTO fromEntity(Hecho hecho) {
        HechoOutputDTO dto = new HechoOutputDTO();
        dto.id = hecho.getId();
        dto.descripcion = hecho.getDescripcion();
        return dto;
    }


}
