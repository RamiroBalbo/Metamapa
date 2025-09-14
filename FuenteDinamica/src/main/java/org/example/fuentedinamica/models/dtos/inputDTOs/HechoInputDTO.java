package org.example.fuentedinamica.models.dtos.inputDTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.ubicacion.Municipio;
import org.springframework.web.multipart.MultipartFile;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Setter
@Getter
@Data
public class HechoInputDTO {
    private String titulo;

    private String descripcion;

    private String categoria;

    private ZonedDateTime fechaDelAcontecimiento;

    private List<String> multimediaPaths;

    private UbicacionInputDTO inputUbicacion;

}
