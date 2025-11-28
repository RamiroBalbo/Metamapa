package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Setter
@Data
@Getter
@NoArgsConstructor
public class CategoriaDTO {
    private String nombre;
    private UUID id;
}