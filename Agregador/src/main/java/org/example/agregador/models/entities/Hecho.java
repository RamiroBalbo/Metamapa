package org.example.agregador.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Personas.Persona;
import org.example.agregador.models.entities.ubicacion.Ubicacion;
import org.example.agregador.strategies.AlgoritmoConversor;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;


@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "Hechos")
public class Hecho {

    private static final long DIAS_PARA_MODIFICAR = 7;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contribuyente_id")
    private Persona contribuyente;

    @Enumerated(EnumType.STRING)
    @Column(name = "Origen", nullable = false)
    private Origen origen;

    @ElementCollection
    @CollectionTable(name = "Etiquetas", joinColumns = @JoinColumn(name = "hecho_id"))
    private List<String> etiquetas;

    @Column(name = "Titulo", nullable = false)
    private String titulo;

    @Column(name = "Descripccion", length = 500, nullable = false)
    private String descripcion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "Categoria_id", nullable = false)
    private Categoria categoria;

    @ElementCollection
    @CollectionTable(name = "Hecho_multimedia_paths", joinColumns = @JoinColumn(name = "hecho_id"))
    @Column(name = "path")
    private List<String> multimediaPaths;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ubicacion_id")
    private Ubicacion ubicacion;

    @Column(name = "Fecha Acontecimiento", nullable = true)
    private ZonedDateTime fechaDelAcontecimiento;

    @Column(name = "Fecha de Carga", nullable = true)
    private ZonedDateTime fechaDeCarga;

    @Column(name = "Denunciado", nullable = true)
    private Boolean hechoDenunciado;

    private Estado estado;

    @ElementCollection
    @CollectionTable(name = "hecho_algoritmos", joinColumns = @JoinColumn(name = "hecho_id"))
    @Column(name = "algoritmo")
    @Convert(converter = AlgoritmoConversor.class)
    private Set<AlgoritmoDeConsenso> algoritmosDeConsenso = new HashSet<>();

    public Boolean esValidoModificarlo() {
        long diasPasados = ChronoUnit.DAYS.between(fechaDeCarga, ZonedDateTime.now(ZoneId.of("UTC")));
        return diasPasados <= DIAS_PARA_MODIFICAR;
    }

    public void marcarConsenso(AlgoritmoDeConsenso unConsenso){
        algoritmosDeConsenso.add(unConsenso);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Hecho hecho = (Hecho) o;
        return Objects.equals(titulo, hecho.titulo) && Objects.equals(descripcion, hecho.descripcion) && Objects.equals(ubicacion, hecho.ubicacion) && Objects.equals(fechaDelAcontecimiento, hecho.fechaDelAcontecimiento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(titulo, descripcion, ubicacion, fechaDelAcontecimiento);
    }

    public void limpiarConsenso(){
        this.algoritmosDeConsenso.clear();
    }

    public Hecho(Persona contribuyente, Origen origen, List<String> etiquetas, String titulo,
                 String descripcion, String categoria, Ubicacion ubicacion,
                 ZonedDateTime fechaDelAcontecimiento) {

        this.contribuyente = contribuyente;
        this.origen = origen;
        this.etiquetas = etiquetas;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = new Categoria(categoria);
        this.ubicacion = ubicacion;
        this.fechaDelAcontecimiento = fechaDelAcontecimiento;
        this.fechaDeCarga = ZonedDateTime.now(ZoneId.of("UTC"));
        this.hechoDenunciado = false;
    }

}