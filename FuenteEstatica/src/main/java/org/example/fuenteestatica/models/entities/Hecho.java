package org.example.fuenteestatica.models.entities;

import com.opencsv.bean.CsvBindByName;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name="Hechos")
public class Hecho {
    @Id
    @GeneratedValue(strategy= GenerationType.AUTO)
    private UUID id;

    @CsvBindByName(column = "Título")
    @Column(name="Titulo")
    private String Titulo;

    @CsvBindByName(column = "Descripción")
    @Column(name="Descripcion", length=500)
    private String Descripcion;

    @CsvBindByName(column = "Categoría")
    @Column(name="Categoria")
    private String Categoria;

    @CsvBindByName(column = "Latitud")
    @Column(name="Latitud")
    private float Latitud;

    @CsvBindByName(column = "Longitud")
    @Column(name="Longitud")
    private float Longitud;

    @CsvBindByName(column = "Fechadelhecho")
    @Column(name="Fecha_hecho")
    private String Fechadelhecho;

}