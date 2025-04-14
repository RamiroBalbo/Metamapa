package domain.persona;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.datos.Origen;

import java.util.List;
import java.util.function.Function;

import static domain.datos.Origen.contribuyente;

public class Visualizador {

    public void visualizar(Hecho hecho) {
        String nombreContribuyente = hecho.getContribuyente().getNombre();
        String apellidoContribuyente = hecho.getContribuyente().getApellido();
        Integer edadContribuyente = hecho.getContribuyente().edad();

        if (hecho.getOrigen() == contribuyente) {
            System.out.println("Nombre del contribuyente: " + nombreContribuyente);
            if (apellidoContribuyente != null) {System.out.println("Apellido del contribuyente: " + apellidoContribuyente);}
            if (edadContribuyente != null) {System.out.println("Edad del contribuyente: " + edadContribuyente);}
        }
        System.out.println("Título: " + hecho.getTitulo());
        System.out.println("Descripción: " + hecho.getDescripcion());
        System.out.println("Fecha: " + hecho.getFecha());
        System.out.println("Ubicación: " + hecho.getUbicacion());
        System.out.println("Origen: " + hecho.getOrigen());
        System.out.println("Etiqueta: " + hecho.getEtiqueta());
    }

    public void visualizar(Coleccion coleccion) {
        System.out.println("Título de la colección: " + coleccion.getTitulo());
        System.out.println("Descripción de la colección: " + coleccion.getDescripcion());
        coleccion.getHechos().forEach(this::visualizar);
    }


}
