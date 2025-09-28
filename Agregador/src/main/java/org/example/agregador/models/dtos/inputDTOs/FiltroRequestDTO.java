package org.example.agregador.models.dtos.inputDTOs;

import lombok.Data;
import lombok.Getter;
import org.example.agregador.models.entities.filtro.TipoFiltro;

@Getter
@Data
public class FiltroRequestDTO {
    private TipoFiltro tipoFiltro;
    private Object dto;
}
