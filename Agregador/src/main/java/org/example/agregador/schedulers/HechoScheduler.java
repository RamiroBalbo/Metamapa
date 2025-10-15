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

    // Actualiza HechoRepository
    @Scheduled(cron = "0 0 * * * *")
    @PostConstruct
    public void actualizarHechos() {
        List<Hecho> hechosTraidos = importadorDeFuentes.traerHechosDeFuentes();
        List<Hecho> hechosNuevos = new ArrayList<>();

        for (Hecho h : hechosTraidos) {
            String titulo = h.getTitulo();
            if (titulo == null || titulo.isBlank()) continue; // ignorar sin título

            // si ya existe en la BD (por título), lo saltamos
            if (hechoRepository.existsByTitulo(titulo)) continue;

            Hecho guardado = hechoRepository.save(h); // devuelve la entidad persistida
            hechosNuevos.add(guardado);
        }

        // llamás al otro método con la lista real de hechos guardados
        coleccionService.actualizarHechosDeColecciones(hechosNuevos);
    }



    @Scheduled(cron="0 0 1 * * *")
    public void ejecutarAlgoritmo() {
        List<Coleccion> colecciones  = coleccionRepository.findAll();
        colecciones.forEach(coleccion -> coleccion.getHechos().forEach(Hecho::limpiarConsenso)); //limpia los consenso de los hechos para que este actualizado

        colecciones.forEach(Coleccion::actuarSegunAlgoritmo);

        coleccionRepository.saveAll(colecciones);
    }
}
