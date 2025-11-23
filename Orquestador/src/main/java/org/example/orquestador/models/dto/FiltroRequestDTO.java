package org.example.orquestador.models.dto;

import lombok.Data;
import org.example.orquestador.models.entities.TipoFiltro;

import java.time.ZonedDateTime;

@Data
public class FiltroRequestDTO {
    private TipoFiltro tipoFiltro;
    private String valor;

    private ZonedDateTime fechaDesde;
    private ZonedDateTime fechaHasta;

    private String provincia;
    private String municipio;
    private String ciudad;
}
