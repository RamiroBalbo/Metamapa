package org.example.agregador.schedulers.estadisticas;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NamedStoredProcedureQuery;
import jakarta.persistence.StoredProcedureQuery;
import org.example.agregador.schedulers.estadisticas.entidades.EstadisticaCalculada;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.repositories.ICategoriaRepository;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.schedulers.estadisticas.entidades.EstadisticaTipo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.stream.Collectors;

enum TipoDeCampo {
    EstadisticaFecha,
    EstadisticaString,
    EstadisticaNumerica,
}

@Service
public class GeneradorDeEstadisticaService {
    @Autowired
    private IColeccionesRepository coleccionRepository;
    @Autowired
    private ICategoriaRepository categoriaRepository;
    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private EntityManager entityManager;

    @Scheduled(cron = "0 0 0 * * *")
    public void generarEstadisticas() {

    }


    private void enviarTodasLasEstadisticas(List<EstadisticaCalculada> estadisticas) {
        try {
            WebClient webClient = WebClient.create("http://localhost:8084");

            webClient.post()
                    .uri("/estadisticas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(estadisticas)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

        } catch (Exception e) {
            System.err.println("Error al enviar estadística: " + e.getMessage());
        }
    }


    private List<EstadisticaCalculada> categoriaConMasHechos (){
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("categoria_con_mas_hechos");
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(r -> new EstadisticaCalculada((String) r[0], ((Number) r[1]).longValue(), EstadisticaTipo.STRING_NUMERO))
                .collect(Collectors.toList());
    } //PRIMERO LLEGA EL NOMBRE DE LA CATEGORIA, DESPUES LA CANTIDAD DE HECHOS.


    private List<EstadisticaCalculada> provinciaMasOcurrenteEnCadaColeccion (){
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("mayor_provincia_por_coleccion");
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(r -> new EstadisticaCalculada((String) r[0], ((String) r[1]), EstadisticaTipo.STRING_STRING))
                .collect(Collectors.toList());
    } //PRIMERO LLEGA EL TITULO DE LA COLECCION, DESPUES LA CATEGORIA.


    private List<EstadisticaCalculada> mayorCategoriaPorProvincia(){
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("mayor_categoria_por_provincia");
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(r -> new EstadisticaCalculada((String) r[0], ((String) r[1]), EstadisticaTipo.STRING_STRING))
                .collect(Collectors.toList());
    } //PRIMERO LLEGA LA PROVINCIA, DESPUES LA CATEGORIA.


    private List<EstadisticaCalculada> horaConMayorCantidadDeHechosSegunCategoria(){
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("hora_con_mayor_cantidad_de_hechos_segun_categoria");
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(r -> new EstadisticaCalculada((String) r[0], ((Number) r[1]).longValue(), EstadisticaTipo.STRING_NUMERO))
                .collect(Collectors.toList());
    } //PRIMERO LLEGA LA CATEGORIA, DESPUÉS LA HORA (SOLO LA HORA)


    //TODO: CALCULO DE SPAM
}

/*
private void provinciaMasOcurrenteEnCadaColeccion() {
    List<Coleccion> colecciones = coleccionRepository.findAll();

    for (Coleccion coleccion : colecciones) {
        Stream<Provincia> provincias = coleccion.getHechos().stream().map(hecho -> hecho.getUbicacion().
                getProvincia());

        Map<Provincia, Long> conteo = provincias
                .collect(Collectors.groupingBy(provincia -> provincia, Collectors.counting()));

        Optional<Map.Entry<Provincia, Long>> masFrecuente = conteo.entrySet().stream() .max(Map.Entry.comparingByValue());


        String descripcion = masFrecuente
                .map(entry -> "De la colección: " + coleccion.getTitulo() +
                        " la provincia con mayor cantidad de hechos reportados es " + entry.getKey().getNombre())
                .orElse("En colección: " + coleccion.getTitulo() + " no hay provincias");

        enviarEstadistica(TipoDeCampo.EstadisticaNumerica, "provincia_mas_ocurrente_en_cada_colección", descripcion, masFrecuente.map(Map.Entry::getKey).orElse(null));
    }

}

private void categoriaConMasHechos(){
    List<Categoria> categorias = categoriaRepository.findAll();


    Map<String, Long> conteo = hechoRepository.findAll().stream()
            .collect(Collectors.groupingBy(
                    hecho -> hecho.getCategoria().getNombre(),
                    Collectors.counting()
            ));


}

private void enviarEstadistica(TipoDeCampo tipoDeCampo, String titulo, String descripcion, Object valor) {
    try {
        Map<String, Object> estadistica = new HashMap<>();
        estadistica.put("tipoDeCampo", tipoDeCampo);
        estadistica.put("titulo", titulo);
        estadistica.put("descripcion", descripcion);
        estadistica.put("valor", valor);

        estadistica.put("timestamp", ZonedDateTime.ofInstant(Instant.now(), ZoneId.of("UTC")));

        WebClient webClient = WebClient.create("http://localhost:8084");

        webClient.put()
                .uri("/estadisticas")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(estadistica)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    } catch (Exception e) {

        System.err.println("Error al enviar estadística: " + e.getMessage());
    }
}
*/