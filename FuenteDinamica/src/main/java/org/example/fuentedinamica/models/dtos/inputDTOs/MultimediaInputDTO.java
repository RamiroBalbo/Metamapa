package org.example.fuentedinamica.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
public class MultimediaInputDTO {
    private byte[] contenido;
    private String nombreArchivo;
}
