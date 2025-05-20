package org.example.fuenteproxy.services;

import org.example.fuenteproxy.models.ApiDesastreDTO;
import org.example.fuenteproxy.models.ApiDesastresResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class ApiService {
    private WebClient webClient;

    public ApiService(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder.baseUrl("https://api-ddsi.disilab.ar/public").build();
    }

    public Mono<List<ApiDesastreDTO>> getAllDesastres(){ // TODO feli: hacer la paginacion
        return webClient.get().
                uri("/desastres").
                retrieve().
                bodyToMono(ApiDesastresResponseDTO.class).
                map(ApiDesastresResponseDTO::getData);
    }
    
    public Mono<ApiDesastreDTO> getDesastreById(Long id){ //Esto lo agregue por la especificacion de la api
        return webClient.
                get().
                uri("/desastres/{id}",id).
                retrieve().
                bodyToMono(ApiDesastreDTO.class);
    }
}
