package domain.datos;

import domain.filtro.Filtro;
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
        List<Filtro> criteriosDePertenencia = new ArrayList<>();
    }

    // Este metodo se usa cuando se agrega o remueve un criterio, por lo que la coleccion se debe actualizar
    private void reloadCriterio() {
        agregarHechosSegunCriterios();
        removerHechosSegunCriterios();
    }

    public void agregarHechosSegunCriterios() {
        List<Hecho> hechosSegunCriterio = aplicarCriterios();

        hechos.addAll(hechosSegunCriterio);
    }

    public void removerHechosSegunCriterios() {
        List<Hecho> hechosSegunCriterio = aplicarCriterios();

        hechos.removeAll(hechosSegunCriterio);
    }

    // TODO: Repeticion de codigo con obtenerHechosFiltrados de Visualizador
    public List<Hecho> aplicarCriterios() {
        List<Hecho> hechosInicial = fuente.importarHechos(); // Lista de hechos inicial

        List<Hecho> hechosSegunCriterio = this
                .criteriosDePertenencia
                .stream()
                .reduce(hechosInicial,
                        (hechos, filtro) -> filtro.aplicarFiltro(hechos),
                        (h1, h2) -> h1);

        this.fuente.setOrigenDeTodosLos(hechosSegunCriterio);

        this.fuente.setFechaDeCargaDeTodosLos(hechosSegunCriterio);

        return hechosSegunCriterio;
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
