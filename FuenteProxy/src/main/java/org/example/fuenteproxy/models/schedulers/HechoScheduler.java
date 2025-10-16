package org.example.fuenteproxy.models.schedulers;

import jakarta.annotation.PostConstruct;
import org.example.fuenteproxy.services.IHechoService;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;


@Component
public class HechoScheduler {
    private static final Logger logger = LoggerFactory.getLogger(HechoScheduler.class);
    private IHechoService hechoService;

    public HechoScheduler(IHechoService hechoService) {
        this.hechoService = hechoService;
    }

    @Scheduled(cron = "0 0 8 * * MON")
    @PostConstruct
    public void actualizarHechos () {
        logger.info("Actualizando hechos...");
        hechoService.obtenerMasHechosDeApis();
        logger.info("Hechos actualizados");
    }

    /*
    @Scheduled(fixedRate = 300000)
    public void reloadHechos(){
        hechoService.reloadData().doOnSuccess(v->logger.info("Actualizacion de hechos completado")).
                doOnError(e->logger.error("Error en la actualizacion de hechos: {}",e.getMessage())).
                subscribe();

    }
    */

}
