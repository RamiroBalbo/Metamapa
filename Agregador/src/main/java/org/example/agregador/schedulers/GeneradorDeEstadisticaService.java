package org.example.agregador.schedulers;

import org.example.agregador.models.dtos.outputDTOs.EstadisticaSalida;
import org.example.agregador.models.entities.Categoria;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.ubicacion.Provincia;
import org.example.agregador.models.repositories.ICategoriaRepository;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

    @Scheduled(cron = "0 0 0 * * *")
    public void generarEstadisticas() {
        List<EstadisticaSalida> todas = Stream.of(
                categoriaMasReportada(),
                provinciaMasPorColeccion(),
                provinciaMasPorCategoria("Delito"),
                horaMasPorCategoria("Delito"),
                solicitudesSpam()
        ).flatMap(List::stream).collect(Collectors.toList());

        enviarTodasLasEstadisticas(todas);
    }

    public List<EstadisticaSalida> categoriaMasReportada() {
        return hechoRepository.categoriaConMasHechos().stream().map(r -> new EstadisticaSalida((String) r[0], (Long) r[1])).collect(Collectors.toList());
    }


    public List<EstadisticaSalida> provinciaMasPorColeccion() {
        return coleccionRepository.contarHechosPorProvincia().stream()
                .map(r -> new EstadisticaSalida((String) r[0], (Long) r[1]))
                .collect(Collectors.toList());
    }


    public List<EstadisticaSalida> provinciaMasPorCategoria(String categoria) {
        return hechoRepository.provinciaConMasHechosDeCategoria(categoria).stream()
                .map(r -> new EstadisticaSalida((String) r[0], (Long) r[1]))
                .collect(Collectors.toList());
    }


    public List<EstadisticaSalida> horaMasPorCategoria(String categoria) {
        return hechoRepository.horaConMasHechosDeCategoria(categoria).stream()
                .map(r -> new EstadisticaSalida(String.valueOf(r[0]), ((Number) r[1]).longValue()))
                .collect(Collectors.toList());
    }

    public List<EstadisticaSalida> solicitudesSpam() {
        return hechoRepository.hechosDenunciados().stream()
                .map(r -> new EstadisticaSalida(String.valueOf(r[0]), (Long) r[1]))
                .collect(Collectors.toList());
    }

    private void enviarTodasLasEstadisticas(List<EstadisticaSalida> estadisticas) {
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