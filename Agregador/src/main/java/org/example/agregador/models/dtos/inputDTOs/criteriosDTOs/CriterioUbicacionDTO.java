package org.example.agregador.models.dtos.inputDTOs.criteriosDTOs;

import lombok.Data;
import lombok.Getter;

@Getter
@Data
public class CriterioUbicacionDTO extends CriterioDTO {
    private String ciudad;
    private String provincia;
    private String municipio;

    public CriterioUbicacionDTO() {

    }

    public CriterioUbicacionDTO(String ciudad, String provincia, String municipio) {
        this.ciudad = ciudad;
        this.provincia = provincia;
        this.municipio = municipio;
    }
}
