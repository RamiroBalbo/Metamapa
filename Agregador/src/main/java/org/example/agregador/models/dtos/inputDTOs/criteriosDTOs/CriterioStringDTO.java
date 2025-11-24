package org.example.agregador.models.dtos.inputDTOs.criteriosDTOs;

import lombok.Data;
import lombok.Getter;

@Getter
@Data
public class CriterioStringDTO extends CriterioDTO {
    private String cadena;

    public CriterioStringDTO() {

    }

    public CriterioStringDTO(String cadena) {
        this.cadena = cadena;
    }
}
