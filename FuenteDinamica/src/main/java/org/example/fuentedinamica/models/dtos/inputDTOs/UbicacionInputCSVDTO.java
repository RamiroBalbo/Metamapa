package org.example.fuentedinamica.models.dtos.inputDTOs;

import com.opencsv.bean.CsvBindByName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionInputCSVDTO {
    private UUID id;

    @CsvBindByName(column = "nombre_provincia")
    private String provincia;

    @CsvBindByName(column = "nombre_departamento")
    private String municipio;

    @CsvBindByName(column = "nombre_geografico")
    private String ciudad;

    private String calle;
    private Integer altura;
    private Double latitud;
    private Double longitud;

    public UbicacionInputCSVDTO(Double latitud, Double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
        this.calle = null;
        this.altura = null;
        this.municipio = null;
        this.provincia = null;
        this.ciudad = null;
    }
}