package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Data
@NoArgsConstructor
public class CategoriaDTO {
    private String nombre;
    private UUID id;
}