package org.example.fuenteestatica.services.impl;

import jakarta.annotation.PostConstruct;
import org.example.fuenteestatica.models.entities.FuenteEstatica;
import org.example.fuenteestatica.models.repositories.IFuenteRepository;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.example.fuenteestatica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuenteestatica.models.entities.Hecho;
import org.example.fuenteestatica.models.repositories.IHechoRepository;
import org.example.fuenteestatica.services.IHechoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Import(ModelMapperConfig.class)
@Service
public class HechoService implements IHechoService {

    @Autowired
    private ModelMapper mapperDTO;

    @Autowired
    private IHechoRepository hechoRepository;

    @Autowired
    private IFuenteRepository fuenteRepository;

    @PostConstruct
    public void initOnStartup() {
        System.out.println("=== [STARTUP] Ejecutando carga inicial de hechos ===");
        reloadData();
    }

    @Scheduled(cron = "0 0 1 * * *")
    public void reloadData() {
        System.out.println("=== [RELOAD] Iniciando recarga de hechos ===");

        List<FuenteEstatica> fuentes = (List<FuenteEstatica>) fuenteRepository.findAll();
        System.out.println("Fuentes encontradas: " + fuentes.size());

        List<Hecho> hechosExistentes = (List<Hecho>) hechoRepository.findAll();
        Set<String> titulosExistentes = hechosExistentes.stream()
                .map(Hecho::getTitulo)
                .collect(Collectors.toSet());
        System.out.println("Hechos ya existentes en la BD: " + titulosExistentes.size());

        for (FuenteEstatica fuente : fuentes) {
            System.out.println("Procesando fuente: " + fuente);

            try {
                List<Hecho> hechos = fuente.importHechosFromFile();
                System.out.println("Hechos importados desde fuente: " + hechos.size());

                List<Hecho> nuevos = hechos.stream()
                        .filter(h -> !titulosExistentes.contains(h.getTitulo()))
                        .toList();
                nuevos.forEach(h -> h.setConsultado(false));

                System.out.println("Hechos nuevos detectados: " + nuevos.size());

                if (!nuevos.isEmpty()) {
                    hechoRepository.saveAll(nuevos);
                    System.out.println("Guardados en BD: " + nuevos.size());

                    titulosExistentes.addAll(
                            nuevos.stream().map(Hecho::getTitulo).toList()
                    );
                } else {
                    System.out.println("No se encontraron hechos nuevos para esta fuente.");
                }

            } catch (IOException e) {
                System.out.println("❌ Error importando hechos desde fuente: " + fuente);
                e.printStackTrace();
                throw new RuntimeException("Error importando hechos desde " + fuente, e);
            }
        }

        System.out.println("=== [RELOAD] Finalizada recarga de hechos ===");
    }



    @Override
    public List<HechoOutputDTO> findAll() {
        List<Hecho> hechos = this.hechoRepository.findHechosByConsultadoFalse();
        hechos.forEach(h -> h.setConsultado(true));
        hechoRepository.saveAll(hechos);
        return hechos.stream().map(hecho -> mapperDTO.map(hecho, HechoOutputDTO.class)).toList();
    }
}
