package org.example.fuenteproxy.models.schedulers;

import org.example.fuenteproxy.services.impl.HechoService;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;


@Component
public class HechoScheduler {
    private static final Logger logger = LoggerFactory.getLogger(HechoScheduler.class);
    private HechoService hechoService;

    public HechoScheduler(HechoService hechoService) {
        this.hechoService = hechoService;
    }

    @Scheduled(fixedRate = 300000)
    public void actualizarHechos(){
        hechoService.actualizarHechos().doOnSuccess(v->logger.info("Actualizacion de hechos completado")).
                doOnError(e->logger.error("Error en la actualizacion de hechos: {}",e.getMessage())).
                subscribe();

    }
}
