package domain.persona;

import domain.datos.Coleccion;
import domain.datos.Hecho;
import domain.filtros.Filtro;
import domain.filtros.FiltroPorEtiqueta;
import lombok.Setter;
import domain.filtros.FiltroPorTitulo;

import java.util.List;

import static domain.datos.Origen.contribuyente;

public class Visualizador {
    @Setter
    private List<Filtro> filtros;

    public void visualizar(Hecho hecho) {
        String nombreContribuyente = hecho.getContribuyente().getNombre();
        String apellidoContribuyente = hecho.getContribuyente().getApellido();
        Integer edadContribuyente = hecho.getContribuyente().edad();

        // Si no es contribuyente que no me muestre nada, igual esto es porque sino se muestra el string vacío
        // también se podría implementar los get sin un label que aclare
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

    public void agregarFiltro(Filtro filtro) {
        filtros.add(filtro);
    }

    //TODO: Hay que testear si o si este metodo
    public List<Hecho> filtrarColeccion(Coleccion coleccion) {
        List<Hecho> hechosInicial = coleccion.getHechos(); // Lista de hechos inicial

        return filtros.stream().reduce(hechosInicial, (hechos, filtro) -> filtro.aplicarFiltro(hechos), (h1, h2) -> h1);
    }
}
