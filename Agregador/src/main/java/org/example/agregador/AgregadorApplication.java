package org.example.agregador;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = {
    "org.example.agregador"
})
@EnableScheduling
public class AgregadorApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgregadorApplication.class, args);
    }

}