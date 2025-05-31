package org.example.fuentedinamica.models.dtos.outputDTOs;

import lombok.Getter;
import lombok.Setter;
import lombok.Data;
import org.example.fuentedinamica.models.entities.enums.FormatosMultimedia;

import java.util.UUID;

@Getter
@Setter
@Data
public class MultimediaOutputDTO {
    private UUID id;
    private String nombreArchivo;
    private FormatosMultimedia formato;
    private Double tamanio;
}
