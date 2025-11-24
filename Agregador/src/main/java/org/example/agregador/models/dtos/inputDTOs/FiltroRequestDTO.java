package org.example.agregador.models.dtos.inputDTOs;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.agregador.models.entities.filtro.TipoFiltro;

import java.time.ZonedDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FiltroRequestDTO {

    private TipoFiltro tipoFiltro;

    // Para filtros simples por texto: título, etiqueta, categoría, contribuyente, origen, etc.
    private String valor;

    // Para filtros por fecha (acontecimiento o carga)
    private ZonedDateTime fechaDesde; // ISO-8601 o el formato que estén usando
    private ZonedDateTime fechaHasta;

    // Para filtro por ubicación
    private String provincia;
    private String municipio;
    private String ciudad;

}

