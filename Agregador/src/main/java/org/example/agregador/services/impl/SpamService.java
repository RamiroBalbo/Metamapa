package org.example.agregador.services.impl;

import jakarta.annotation.PostConstruct;
import org.example.agregador.models.entities.spam.SpamDetector;
import org.springframework.scheduling.annotation.Scheduled;

public class SpamService {
    @PostConstruct
    public void inicializarSpam() {
        SpamDetector.init();
    }

    @Scheduled(cron = "0 0 3 * * *")
    public void entrenarModelo() {
        SpamDetector.entrenarModelo();
    }
}
