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
        agregar(filtro);
    }

    // Este metodo se usa cuando se agrega o remueve un criterio, por lo que la coleccion se debe actualizar
    private void reloadCriterio() {
        agregarHechosSegunCriterios();
        removerHechosSegunCriterios();
    }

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

    public void agregar(Filtro criterio) {
        this.criteriosDePertenencia.add(criterio);

        reloadCriterio();
    }

    public void remover(Filtro criterio) {
        this.criteriosDePertenencia.remove(criterio);

        reloadCriterio();
    }

    public void agregar(Hecho hecho){
        this.hechos.add(hecho);
    }

    public void remover(Hecho hecho) {
        this.hechos.remove(hecho);
    }
}
