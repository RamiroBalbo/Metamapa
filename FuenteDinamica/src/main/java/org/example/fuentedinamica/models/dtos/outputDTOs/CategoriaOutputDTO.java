package org.example.fuentedinamica.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;

import java.util.UUID;

@Setter
@Data
public class CategoriaOutputDTO {
    private String nombre;
    private UUID id;
}
