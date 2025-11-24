package org.example.agregador.schedulers;

import jakarta.annotation.PostConstruct;
import org.example.agregador.models.entities.Coleccion;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.repositories.IColeccionesRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.services.IColeccionService;
import org.example.agregador.services.IHechoService;
import org.example.agregador.services.IimportadorDeFuentes;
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


    @Scheduled(cron = "0 0 * * * *")
    @PostConstruct
    public void actualizarHechos() {
        List<Hecho> hechosTraidos = importadorDeFuentes.traerHechosDeFuentes();
        if (hechosTraidos == null || hechosTraidos.isEmpty()) {
            System.out.println("No se trajeron hechos nuevos de las fuentes.");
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
            System.out.println("No se encontraron hechos nuevos para guardar.");
        }
    }

    private void guardarHechos(List<Hecho> hechosParaGuardar) {

        System.out.println("Guardando " + hechosParaGuardar.size() + " hechos nuevos...");
        List<Hecho> hechosGuardados = hechoRepository.saveAll(hechosParaGuardar);
        System.out.println("Hechos guardados correctamente.");



        System.out.println("Actualizando colecciones con los nuevos hechos...");
        coleccionService.actualizarHechosDeColecciones(hechosGuardados);
        System.out.println("Proceso de actualización de hechos completado.");
    }



    @Scheduled(cron="0 0 1 * * *")
    public void ejecutarAlgoritmo() {
        List<Coleccion> colecciones  = coleccionRepository.findAll();
        colecciones.forEach(coleccion -> coleccion.getHechos().forEach(Hecho::limpiarConsenso)); //limpia los consenso de los hechos para que este actualizado

        colecciones.forEach(Coleccion::actuarSegunAlgoritmo);

        coleccionRepository.saveAll(colecciones);
    }
}
