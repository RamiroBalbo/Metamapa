package org.example.fuenteestatica.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.example.fuenteestatica.models.entities.enums.FormatoArchivo;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

//TODO: Input para que el administardor cree una fuente
@Getter
@Setter
@Data
public class FuenteInputDTO {
    private MultipartFile archivo;
    private FormatoArchivo formato;
}
