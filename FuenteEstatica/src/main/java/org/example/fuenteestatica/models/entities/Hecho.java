package org.example.fuenteestatica.models.entities;

import com.opencsv.bean.CsvBindByName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter

public class Hecho {
    @CsvBindByName(column = "Título")
    private String Titulo;

    @CsvBindByName(column = "Descripción")
    private String Descripcion;

    @CsvBindByName(column = "Categoría")
    private String Categoria;

    @CsvBindByName(column = "Latitud")
    private float Latitud;

    @CsvBindByName(column = "Longitud")
    private float Longitud;

    @CsvBindByName(column = "Fechadelhecho")
    private String Fechadelhecho;

}