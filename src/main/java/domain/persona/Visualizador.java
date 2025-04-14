package domain.persona;

import domain.datos.Coleccion;
import domain.datos.Hecho;

import java.util.List;
import java.util.function.Function;

public class Visualizador {

    public void visualizarHecho(Hecho hecho) {
        System.out.println("Contribuyente: " + hecho.getContribuyente());
        System.out.println("Título: " + hecho.getTitulo());
        System.out.println("Descripción: " + hecho.getDescripcion());
        System.out.println("Fecha: " + hecho.getFecha());
        System.out.println("Ubicación: " + hecho.getUbicacion());
        System.out.println("Etiqueta: " + hecho.getEtiqueta());
    }

    public void visualizarColeccion(Coleccion coleccion) {
        System.out.println("Título de la colección: " + coleccion.getTitulo());
        System.out.println("Descripción de la colección: " + coleccion.getDescripcion());
        coleccion.getHechos().forEach(this::visualizarHecho);
    }
}
