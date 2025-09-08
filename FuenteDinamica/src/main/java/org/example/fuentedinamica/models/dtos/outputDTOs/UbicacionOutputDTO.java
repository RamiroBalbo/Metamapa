package org.example.fuentedinamica.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Data
@Getter
@Setter
public class UbicacionOutputDTO {
    private UUID id;
    private String provincia;
    private String municipio;
    private String ciudad;
    private String calle;
    private Integer altura;
    private Double latitud;
    private Double longitud;
}
