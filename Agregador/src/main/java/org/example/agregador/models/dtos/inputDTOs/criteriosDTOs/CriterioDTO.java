package org.example.agregador.models.dtos.inputDTOs.criteriosDTOs;

import lombok.Data;
import lombok.Getter;
import org.example.agregador.models.entities.filtro.TipoFiltro;

@Getter
@Data
public class CriterioDTO {
    protected TipoFiltro tipoFiltro;
}
