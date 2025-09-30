package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;

@Data
@Getter
public class ColeccionInputDTO {
    private String TituloColeccion;
    private String DescripcionColeccion;
    private String AlgoritmoDeConsenso;
}
