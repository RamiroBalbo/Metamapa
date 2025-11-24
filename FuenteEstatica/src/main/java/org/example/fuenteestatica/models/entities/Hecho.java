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
    @Column(name="Titulo", nullable = false)
    private String Titulo;

    @CsvBindByName(column = "Descripción")
    @Column(name="Descripcion", length=500, nullable = false)
    private String Descripcion;

    @CsvBindByName(column = "Categoría")
    @Column(name="Categoria", nullable = false)
    private String Categoria;

    @CsvBindByName(column = "Latitud")
    @Column(name="Latitud", nullable = false)
    private float Latitud;

    @CsvBindByName(column = "Longitud")
    @Column(name="Longitud", nullable = false)
    private float Longitud;

    @CsvBindByName(column = "Fechadelhecho")
    @Column(name="Fecha_hecho", nullable = false)
    private String Fechadelhecho;

    @Column(name = "hecho_consultado", nullable = false)
    private Boolean consultado;

}