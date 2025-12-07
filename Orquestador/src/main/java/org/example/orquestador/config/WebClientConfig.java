package org.example.orquestador.config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.boot.web.reactive.function.client.WebClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeStrategies;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClientCustomizer webClientCustomizer() {
        return builder -> {
            final int sizeInBytes = 16 * 1024 * 1024; // 16MB

            final ExchangeStrategies strategies = ExchangeStrategies.builder()
                    .codecs(codecs -> codecs
                            .defaultCodecs()
                            .maxInMemorySize(sizeInBytes))
                    .build();

            builder.exchangeStrategies(strategies);
        };
    }
}