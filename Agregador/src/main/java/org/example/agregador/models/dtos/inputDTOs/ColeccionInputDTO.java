package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;

@Data
@Getter
public class ColeccionInputDTO {
    private String tituloColeccion;
    private String descripcionColeccion;
    private String algoritmoDeConsenso;
}
