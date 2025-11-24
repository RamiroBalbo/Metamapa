package org.example.orquestador.models.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.ZonedDateTime;

@Data
@NoArgsConstructor
public class ColeccionFiltradaRequest {

    private String tipoDeNavegacion;
    private String origen;
    private String categoria;
    private String etiqueta;

    private String provincia;
    private String municipio;
    private String ciudad;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private ZonedDateTime fechaDeInicioDelAcontecimiento;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private ZonedDateTime fechaDeFinDelAcontecimiento;

    private int page = 0;
    private int size = 10;
}
