package org.example.agregador.models.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.consenso.AlgoritmoDeConsenso;
import org.example.agregador.models.entities.Personas.Persona;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Hecho {

    private static final long DIAS_PARA_MODIFICAR = 7;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "contribuyente_id")
    private Persona contribuyente;

    @Enumerated(EnumType.STRING)
    private Origen origen;

    @ElementCollection
    private List<String> etiquetas;

    private String titulo;

    @Column(length = 1000)
    private String descripcion;

    private String categoria;

    private Double lat;

    private Double lon;

    private LocalDate fechaDelAcontecimiento;

    private LocalDate fechaDeCarga;

    private Boolean hechoDenunciado;

    @ElementCollection
    @Enumerated(EnumType.STRING) //Si no se guarda como numeros
    private Set<AlgoritmoDeConsenso> algoritmosDeConsenso = new HashSet<>();

    public Boolean esValidoModificarlo() {
        long diasPasados = ChronoUnit.DAYS.between(fechaDeCarga, LocalDate.now());
        return diasPasados <= DIAS_PARA_MODIFICAR;
    }

    public void marcarConsenso(AlgoritmoDeConsenso unConsenso){
        algoritmosDeConsenso.add(unConsenso);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Hecho hecho = (Hecho) o;
        return Objects.equals(titulo, hecho.titulo) && Objects.equals(descripcion, hecho.descripcion) && Objects.equals(lat, hecho.lat) && Objects.equals(lon, hecho.lon) && Objects.equals(fechaDelAcontecimiento, hecho.fechaDelAcontecimiento);
    }

    @Override
    public int hashCode() {
        return Objects.hash(titulo, descripcion, lat, lon, fechaDelAcontecimiento);
    }

    public void limpiarConsenso(){
        this.algoritmosDeConsenso.clear();
    }

    public Hecho(Persona contribuyente, Origen origen, List<String> etiquetas, String titulo,
                 String descripcion, String categoria, Double lat, Double lon,
                 LocalDate fechaDelAcontecimiento) {

        this.contribuyente = contribuyente;
        this.origen = origen;
        this.etiquetas = etiquetas;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.lat = lat;
        this.lon = lon;
        this.fechaDelAcontecimiento = fechaDelAcontecimiento;
        this.fechaDeCarga = LocalDate.now();
        this.hechoDenunciado = false;
    }

}