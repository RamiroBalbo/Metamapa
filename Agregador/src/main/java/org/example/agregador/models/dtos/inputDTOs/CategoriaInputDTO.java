package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;

import java.util.UUID;

@Getter
@Data
public class CategoriaInputDTO {
    String nombre;
    UUID id;
}
