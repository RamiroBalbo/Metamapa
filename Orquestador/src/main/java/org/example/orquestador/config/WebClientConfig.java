package org.example.orquestador.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient.Builder webClientBuilder() {
        // Define el nuevo límite. 16MB es un valor común y seguro.
        final int sizeInBytes = 16 * 1024 * 1024;

        final ExchangeStrategies strategies = ExchangeStrategies.builder()
                .codecs(codecs -> codecs
                        .defaultCodecs()
                        .maxInMemorySize(sizeInBytes)) // <-- Aumenta el límite del buffer aquí
                .build();

        return WebClient.builder()
                .exchangeStrategies(strategies);
    }
}