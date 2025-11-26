package org.example.agregador.schedulers;

import jakarta.annotation.PostConstruct;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.IHechoService;
import org.example.agregador.services.IimportadorDeFuentes;
import org.example.agregador.services.impl.ColeccionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class HechoScheduler {
    @Autowired
    private IHechoRepository hechoRepository;
    @Autowired
    private IColeccionesRepository coleccionRepository;
    @Autowired
    private IimportadorDeFuentes importadorDeFuentes;
    @Autowired
    private IColeccionService coleccionService;
    @Autowired
    private IHechoService hechoService;

    private static final Logger logger = LoggerFactory.getLogger(ColeccionService.class);


    @Scheduled(fixedRate = 300000)
    @PostConstruct
    public void actualizarHechos() {
        List<Hecho> hechosTraidos = importadorDeFuentes.traerHechosDeFuentes();
        if (hechosTraidos == null || hechosTraidos.isEmpty()) {
            logger.info("No se trajeron hechos nuevos de las fuentes.");
            return;
        }

        List<String> titulosAVerificar = hechosTraidos.stream()
                .map(Hecho::getTitulo)
                .filter(titulo -> titulo != null && !titulo.isBlank())
                .toList();


        Set<String> titulosExistentes = hechoRepository.findTitulosExistentes(titulosAVerificar);

        List<Hecho> hechosParaGuardar = hechosTraidos.stream()
                .filter(h -> h.getTitulo() != null && !h.getTitulo().isBlank() && !titulosExistentes.contains(h.getTitulo()))
                .toList();

        if (!hechosParaGuardar.isEmpty()) {
            guardarHechos(hechosParaGuardar);
        } else {
            logger.info("No se encontraron hechos nuevos para guardar.");
        }
    }

    private void guardarHechos(List<Hecho> hechosParaGuardar) {

        logger.info("Guardando {} hechos nuevos...", hechosParaGuardar.size());
        List<Hecho> hechosGuardados = hechoRepository.saveAll(hechosParaGuardar);
        logger.info("Hechos guardados correctamente.");



        logger.info("Actualizando colecciones con los nuevos hechos...");
        coleccionService.actualizarHechosDeColecciones(hechosGuardados);
        logger.info("Proceso de actualización de hechos completado.");
    }



    @Scheduled(cron="0 0 1 * * *")
    public void ejecutarAlgoritmo() {
        List<Coleccion> colecciones  = coleccionRepository.findAll();
        colecciones.forEach(coleccion -> coleccion.getHechos().forEach(Hecho::limpiarConsenso)); //limpia los consenso de los hechos para que este actualizado

        colecciones.forEach(Coleccion::actuarSegunAlgoritmo);

        coleccionRepository.saveAll(colecciones);
    }
}
