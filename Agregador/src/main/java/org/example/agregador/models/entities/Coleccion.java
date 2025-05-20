package org.example.agregador.models.entities;

import domain.datos.Hecho;
import domain.filtro.Filtro;
import domain.fuente.FuenteEstatica;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class Coleccion {
    private UUID idColeccion;
    private String titulo;
    private String descripcion;
    private List<domain.datos.Hecho> hechos;
    private FuenteEstatica fuente;
    private List<Filtro> criteriosDePertenencia;


    public Coleccion(String titulo, String descripcion) {
        this.idColeccion = UUID.randomUUID();
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechos = new ArrayList<Hecho>();
        this.criteriosDePertenencia = new ArrayList<Filtro>();
    }

}
