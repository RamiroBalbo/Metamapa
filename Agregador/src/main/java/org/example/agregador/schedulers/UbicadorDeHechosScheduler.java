package org.example.agregador.schedulers;

import org.example.agregador.models.dtos.inputDTOs.UbicacionInputDTO;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.IUbicacionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
public class UbicadorDeHechosScheduler {

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IUbicacionService ubicacionService;
    
    private final WebClient webClient = WebClient.create();

    private final ParameterizedTypeReference<Map<String, Object>> mapTypeRef =
            new ParameterizedTypeReference<>() {};

    @Scheduled(fixedRate = 300000)
    public void enriquecerHechosConUbicacion() {
        System.out.println("[Ubicador GEOREF] Iniciando tarea...");

        Page<Hecho> hechosParaProcesar = hechoRepository.findHechosSinProvinciaYMunicipio(PageRequest.of(0, 50));

        if (hechosParaProcesar.isEmpty()) {
            System.out.println("[Ubicador GEOREF] No hay hechos para procesar.");
            return;
        }

        System.out.println("[Ubicador GEOREF] Procesando " + hechosParaProcesar.getNumberOfElements() + " hechos.");

        for (Hecho hecho : hechosParaProcesar) {

            if (Thread.currentThread().isInterrupted()) {
                System.out.println("[Ubicador GEOREF] Deteniendo tarea por cierre de aplicación.");
                break;
            }

            try {
                Double lat = hecho.getUbicacion().getLatitud();
                Double lon = hecho.getUbicacion().getLongitud();

                Map<String, Object> respuesta = webClient.get()
                        .uri(uriBuilder -> uriBuilder
                                .scheme("https")
                                .host("apis.datos.gob.ar")
                                .path("/georef/api/ubicacion")
                                .queryParam("lat", lat)
                                .queryParam("lon", lon)
                                .queryParam("campos", "provincia.nombre,departamento.nombre")
                                .build())
                        .retrieve()
                        .bodyToMono(mapTypeRef)
                        .block();

                if (respuesta != null) {

                    Map<String, Object> ubicacion = (Map<String, Object>) respuesta.get("ubicacion");
                    Map<String, Object> provinciaMap = (Map<String, Object>) ubicacion.get("provincia");
                    Map<String, Object> municipioMap = (Map<String, Object>) ubicacion.get("departamento");

                    UbicacionInputDTO input = new UbicacionInputDTO();

                    String nuevaProvincia = (String) provinciaMap.get("nombre");
                    String nuevoMunicipio = (String) municipioMap.get("nombre");

                    if ("Ciudad Autónoma de Buenos Aires".equals(nuevaProvincia)) {
                        nuevaProvincia = "Ciudad de Buenos Aires";
                    }
                    if ("Tierra del Fuego, Antártida e Islas del Atlántico Sur".equals(nuevaProvincia)) {
                        nuevaProvincia = "Tierra del Fuego";
                    }//ESTO LO METI PORQUE NOSOTROS LA GUARDAMOS CON NOMBRE DISTINTO

                    input.setProvincia(nuevaProvincia);
                    input.setMunicipio(nuevoMunicipio);
                    input.setLatitud(hecho.getUbicacion().getLatitud());
                    input.setLongitud(hecho.getUbicacion().getLongitud());
                    input.setAltura(hecho.getUbicacion().getAltura());
                    input.setCalle(hecho.getUbicacion().getCalle());

                    ubicacionService.update(hecho.getUbicacion().getId(), input);
                }
                Thread.sleep(4000);

            } catch (Exception e) {
                System.err.println("Error al procesar hecho " + hecho.getId() + " con GEOREF: " + e.getMessage());
            }
        }
        System.out.println("[Ubicador GEOREF] Lote completado.");
    }
}