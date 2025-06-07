package org.example.fuenteestatica.models.dtos.inputDTOs;

import lombok.Getter;
import lombok.Setter;
import org.example.fuenteestatica.models.entities.Persona;
import org.example.fuenteestatica.models.entities.enums.FormatoArchivo;

import java.io.File;

//TODO: Input para que el administardor cree una fuente
@Getter
@Setter
public class FuenteInputDTO {
    private File archivo;
    private FormatoArchivo formato;
    private Persona administrador;
}
