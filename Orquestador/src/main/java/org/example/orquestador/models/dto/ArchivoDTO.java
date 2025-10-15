package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@Getter
@NoArgsConstructor
public class ArchivoDTO {
    private String nombreArchivo;
    private String formato;
    private String contenido;
}
