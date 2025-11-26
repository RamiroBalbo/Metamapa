package org.example.fuentedinamica.models.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.ubicacion.Ubicacion;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name="Hechos")
public class Hecho {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Size(max = 500)
    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ubicacion_id")
    private Ubicacion ubicacion;

    @Column(name = "fechaDelAconetecimiento", nullable = false)
    private ZonedDateTime fechaDelAcontecimiento;

    @Column(name = "fechaDeCarga", nullable = false)
    private ZonedDateTime fechaDeCarga;

    @Column(name = "hechoConsultado", nullable = false)
    private Boolean consultado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "contribuyente_id", nullable = true)
    private Persona contribuyente;

    @ElementCollection
    @CollectionTable(name = "Hecho_multimedia_paths", joinColumns = @JoinColumn(name = "hecho_id"))
    @Column(name = "path")
    private List<String> multimediaPaths;

    public Hecho() {
        this.consultado = false;
    }
}