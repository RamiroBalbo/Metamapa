package org.example.fuenteestatica.models.entities;

import com.opencsv.bean.CsvBindByName;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class HechoCSV {

    @CsvBindByName(column = "Título")
    private String Título;

    @CsvBindByName(column = "Descripción")
    private String Descripción;

    @CsvBindByName(column = "Categoría")
    private String Categoría;

    @CsvBindByName(column = "Latitud")
    private Double Latitud;

    @CsvBindByName(column = "Longitud")
    private Double Longitud;

    @CsvBindByName(column = "Fechadelhecho")
    private String Fechadelhecho;
}