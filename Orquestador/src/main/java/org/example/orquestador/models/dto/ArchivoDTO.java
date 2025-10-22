package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.orquestador.models.entities.FormatoArchivo;

@Data
@Getter
@NoArgsConstructor
public class ArchivoDTO {
    private String nombreArchivo;
    private FormatoArchivo formato;
    private String contenido;
}
