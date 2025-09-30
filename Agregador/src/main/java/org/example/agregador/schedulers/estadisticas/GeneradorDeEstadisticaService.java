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
import org.example.agregador.schedulers.estadisticas.entidades.TipoDeCampo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class GeneradorDeEstadisticaService {
    @Autowired
    private EntityManager entityManager;

    @Scheduled(cron = "0 0 0 * * *")
    public void generarEstadisticas() {
        List<EstadisticaCalculada> estadisticas = new ArrayList<>();

        estadisticas.addAll(categoriaConMasHechos());
        estadisticas.addAll(provinciaMasOcurrenteEnCadaColeccion());
        estadisticas.addAll(mayorCategoriaPorProvincia());
        estadisticas.addAll(horaConMayorCantidadDeHechosSegunCategoria());

        enviarTodasLasEstadisticas(estadisticas);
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
                .map(r -> new EstadisticaCalculada((String) r[0], ((Number) r[1]).longValue(), TipoDeCampo.EstadisticaNumerica))
                .collect(Collectors.toList());
    } //PRIMERO LLEGA EL NOMBRE DE LA CATEGORIA, DESPUES LA CANTIDAD DE HECHOS.


    private List<EstadisticaCalculada> provinciaMasOcurrenteEnCadaColeccion (){
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("mayor_provincia_por_coleccion");
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(r -> new EstadisticaCalculada((String) r[0], ((String) r[1]), TipoDeCampo.EstadisticaString))
                .collect(Collectors.toList());
    } //PRIMERO LLEGA EL TITULO DE LA COLECCION, DESPUES LA CATEGORIA.


    private List<EstadisticaCalculada> mayorCategoriaPorProvincia(){
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("mayor_categoria_por_provincia");
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(r -> new EstadisticaCalculada((String) r[0], ((String) r[1]), TipoDeCampo.EstadisticaString))
                .collect(Collectors.toList());
    } //PRIMERO LLEGA LA PROVINCIA, DESPUES LA CATEGORIA.


    private List<EstadisticaCalculada> horaConMayorCantidadDeHechosSegunCategoria(){
        StoredProcedureQuery query = entityManager.createStoredProcedureQuery("hora_con_mayor_cantidad_de_hechos_segun_categoria");
        List<Object[]> results = query.getResultList();

        return results.stream()
                .map(r -> new EstadisticaCalculada((String) r[0], ((Number) r[1]).longValue(), TipoDeCampo.EstadisticaNumerica))
                .collect(Collectors.toList());
    } //PRIMERO LLEGA LA CATEGORIA, DESPUÉS LA HORA (SOLO LA HORA)


    //TODO: CALCULO DE SPAM
}