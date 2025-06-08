package org.example.fuenteestatica.models.schedulers;

import org.example.fuenteestatica.services.IHechoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class HechoScheduler {
    private static final Logger logger = LoggerFactory.getLogger(HechoScheduler.class);
    private IHechoService hechoService;

    public HechoScheduler(IHechoService hechoService) {
        this.hechoService = hechoService;
    }

    @Scheduled(fixedRate = 300000)
    public void reloadHechos() throws IOException {
        hechoService.reloadData().doOnSuccess(v->logger.info("Actualizacion de hechos completado")).
                doOnError(e->logger.error("Error en la actualizacion de hechos: {}",e.getMessage())).
                subscribe();
    }
}
