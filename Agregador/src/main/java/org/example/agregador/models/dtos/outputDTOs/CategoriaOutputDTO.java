package org.example.agregador.models.dtos.outputDTOs;

import lombok.Data;
import lombok.Setter;

import java.util.UUID;

@Setter
@Data
public class CategoriaOutputDTO {
    private String nombre;
    private UUID id;
}
