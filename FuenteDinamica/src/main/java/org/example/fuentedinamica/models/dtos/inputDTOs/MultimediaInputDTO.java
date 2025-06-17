package org.example.fuentedinamica.models.dtos.inputDTOs;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
public class MultimediaInputDTO {

    @NotBlank
    private byte[] contenido;

    @NotBlank
    private String nombreArchivo;
}
