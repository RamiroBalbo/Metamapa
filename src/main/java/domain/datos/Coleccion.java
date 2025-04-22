package domain.datos;

import domain.filtro.Filtro;
import domain.filtro.FiltroPorDefecto;
import domain.fuente.Fuente;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Coleccion {
    private String titulo;
    private String descripcion;
    private List<Hecho> hechos;
    private Fuente fuente;
    private List<Filtro> criteriosDePertenencia;


    public Coleccion(String titulo, String descripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.hechos = new ArrayList<Hecho>();
        this.criteriosDePertenencia = new ArrayList<Filtro>();

        FiltroPorDefecto filtro = new FiltroPorDefecto();
        agregarCriterio(filtro);
    }

    // Este metodo se usa cuando se agrega o remueve un criterio, por lo que la coleccion se debe actualizar
//    public void reloadCriterio() {
//        agregarHechosSegunCriterios();
//        removerHechosSegunCriterios();
//    }
//    public void reloadCriterio() {
//        this.hechos.clear(); // <--- LIMPIA los hechos anteriores
//        agregarHechosSegunCriterios();
//        removerHechosSegunCriterios();
//    }
    public void reloadCriterio() {
        this.hechos = new ArrayList<Hecho>();
        agregarHechosSegunCriterios();
        removerHechosSegunCriterios();
    }

    // TODO: Tener en cuenta que cuando se trae un hecho de una fuente no se compara si ese hecho ya tiene una denuncia aceptada
    // Agrega los hechos de la fuente aplicando criterios
    public void agregarHechosSegunCriterios() {
        List<Hecho> hechosSegunCriterio = solicitarHechosAFuente();

        hechos.addAll(hechosSegunCriterio);
    }

    // Remueve los hechos de la coleccion que no cumplen los criterios actuales
    public void removerHechosSegunCriterios() {
        List<Hecho> hechosQueCumplenCriterios = aplicarCriteriosAHechos(this.hechos);

        setHechos(hechosQueCumplenCriterios);
    }

    // TODO: Repeticion de codigo con obtenerHechosFiltrados de Visualizador
    private List<Hecho> solicitarHechosAFuente() {
        List<Hecho> hechosIniciales = this.fuente.importarHechos();

        List <Hecho> hechosSegunCriterio = aplicarCriteriosAHechos(hechosIniciales);

        this.fuente.setOrigenDeTodosLos(hechosSegunCriterio);

        this.fuente.setFechaDeCargaDeTodosLos(hechosSegunCriterio);

        return hechosSegunCriterio;
    }

    private List<Hecho> aplicarCriteriosAHechos(List<Hecho> hechosIniciales){

           return this.criteriosDePertenencia.stream().reduce(hechosIniciales,
                                (hechos, filtro) -> filtro.aplicarFiltro(hechos), (h1, h2) -> h1);
    }

    public void agregarCriterio(Filtro criterio) {
        this.criteriosDePertenencia.add(criterio);
    }

    public void removerCriterio(Filtro criterio) {
        this.criteriosDePertenencia.remove(criterio);
    }

    public void agregarHecho(Hecho hecho){ // Esto lo usamos provisoriamente para los tests
        if(hecho.getEstadoDenuncias() == Estado.Aceptada) {
            throw new RuntimeException("Este hecho no se puede agregar a la coleccion porque tiene una denuncia");
        }
        this.hechos.add(hecho);
    }

    public void removerHecho(Hecho hecho) {
        this.hechos.remove(hecho);
    }
}
