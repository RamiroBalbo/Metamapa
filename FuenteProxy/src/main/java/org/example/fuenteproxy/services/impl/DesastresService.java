package org.example.fuenteproxy.services.impl;

import lombok.*;
import org.example.fuenteproxy.models.dtos.desastres.DesastresDTO;
import org.example.fuenteproxy.models.dtos.desastres.DesastresResponseDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import org.example.fuenteproxy.models.repositories.IHechoRepository;
import org.example.fuenteproxy.services.IDesastresService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

@Import(ModelMapperConfig.class)
@Service
public class DesastresService implements IDesastresService {

    private final WebClient webClient;
    private final IHechoRepository hechoRepository;
    private final ModelMapper modelMapper;

    private String accessToken;

    private final String apiEmail = "ddsi@gmail.com";
    private final String apiPassword = "ddsi2025*";

    @Autowired
    public DesastresService(WebClient.Builder webClientBuilder,
                            IHechoRepository hechoRepository,
                            ModelMapper modelMapper) {
        this.webClient = webClientBuilder.baseUrl("https://api-ddsi.disilab.ar/public").build();
        this.hechoRepository = hechoRepository;
        this.modelMapper = modelMapper;
    }


    private final Function<ClientResponse, Mono<? extends Throwable>> handle4xxError = 
        response -> Mono.error(new RuntimeException("Error 4xx: " + response.statusCode().value()));

    private final Function<ClientResponse, Mono<? extends Throwable>> handle5xxError = 
        response -> Mono.error(new RuntimeException("Error 5xx: " + response.statusCode().value()));

    private void login() {
        try {
            LoginRequestDTO loginRequest = new LoginRequestDTO(apiEmail, apiPassword);

            LoginResponseDTO response = webClient.post()
                    .uri("/api/login")
                    .bodyValue(loginRequest)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, handle4xxError)
                    .onStatus(HttpStatusCode::is5xxServerError, handle5xxError)
                    .bodyToMono(LoginResponseDTO.class)
                    .block();

            if (response == null || response.data == null || response.data.access_token == null) {
                throw new RuntimeException("No se pudo obtener token de acceso");
            }

            this.accessToken = response.data.access_token;

        } catch (Exception e) {
            throw new RuntimeException("Error al loguearse en la API externa", e);
        }
    }


    public List<Hecho> getAllDesastresPaginados() {
        List<Hecho> hechos = new ArrayList<>();
        int page = 1;
        while (true) {
            List<Hecho> lista = getDesastres(page, 100);
            if (lista == null || lista.isEmpty()) break;
            hechos.addAll(lista);
            page++;
        }
        return hechos;
    }


    public List<Hecho> getDesastres(Integer page, Integer perPage) {
        try {
            if (accessToken == null) {
                login();
            }

            DesastresResponseDTO response = webClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/desastres")
                            .queryParam("page", page)
                            .queryParam("per_page", perPage)
                            .build())
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, handle4xxError)
                    .onStatus(HttpStatusCode::is5xxServerError, handle5xxError)
                    .bodyToMono(DesastresResponseDTO.class)
                    .block();

            if (response == null || response.getData() == null) return List.of();

            return response.getData().stream()
                    .map(this::dtoApiAHecho)
                    .toList();

        } catch (Exception e) {
            throw new RuntimeException("Error al obtener desastres de la API externa", e);
        }
    }

    private Hecho dtoApiAHecho (DesastresDTO dto){

        Hecho hecho = new Hecho();

        hecho.setTitulo(dto.getTitulo());
        hecho.setCategoria(dto.getCategoria());
        hecho.setDescripcion(dto.getDescripcion());
        hecho.setLat(dto.getLatitud());
        hecho.setLon(dto.getLongitud());
        hecho.setFechaAcontecimiento(dto.getFecha_hecho());
        hecho.setFechaCarga(dto.getUpdated_at());

        return hecho;
    } //Hice el mapeo explicito para ignorar el created_at y el id. Queria mas control sobre eso


    public Mono<DesastresDTO> getDesastreById(Long id) {
        if (accessToken == null) {
            login();
        }

        return webClient.get()
                .uri("/api/desastres/{id}", id)
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError,
                        response -> Mono.error(new NotFoundException("Desastre con id " + id + " no encontrado")))
                .onStatus(HttpStatusCode::is5xxServerError, handle5xxError)
                .bodyToMono(DesastresDTO.class);
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Getter
    @Setter
    private static class LoginRequestDTO {
        private String email;
        private String password;
    }

    @Data
    @Getter
    @Setter
    private static class LoginResponseDTO {
        private LoginDataDTO data;
    }

    @Data
    @Getter
    @Setter
    private static class LoginDataDTO {
        private String access_token;
        private String token_type;
    }
}
