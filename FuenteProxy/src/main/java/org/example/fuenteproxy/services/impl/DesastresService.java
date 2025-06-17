package org.example.fuenteproxy.services.impl;

import org.example.fuenteproxy.models.dtos.desastres.DesastresDTO;
import org.example.fuenteproxy.models.dtos.desastres.DesastresResponseDTO;
import org.example.fuenteproxy.models.entities.Hecho;
import org.example.fuenteproxy.models.repositories.IHechoRepository;
import org.example.fuenteproxy.services.IDesastresService;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Import(ModelMapperConfig.class)
@Service
public class DesastresService implements IDesastresService {
    private WebClient webClient;
    private IHechoRepository hechoRepository;

    @Autowired
    private ModelMapper modelMapper;

    public DesastresService(WebClient.Builder webClientBuilder,IHechoRepository hechoRepositorio) {
        this.webClient = webClientBuilder.baseUrl("https://api-ddsi.disilab.ar/public").build();
        this.hechoRepository=hechoRepositorio;
    }

    public List<Hecho> getDesastres(Integer pagina, Integer cantHechos){ //Rev
        return webClient.get().
                uri(uriBuilder -> uriBuilder.path("/desastres").
                queryParam("pagina", pagina).
                queryParam("cantidad", cantHechos).build()).
                retrieve().
                bodyToMono(DesastresResponseDTO.class).
                map(lista->lista.getData().stream().
                        map(hecho->modelMapper.map(hecho,Hecho.class)).toList()).block();
    }

    public List<Hecho> getAllDesastresPaginados(){ //preguntar, ver si uso directamente hecho o uso el dto
        List<Hecho> hechos = new ArrayList<>();
        Integer pagina=1;
        while(true){
            List<Hecho> lista = getDesastres(pagina,100); //100 es lo maximo, trae los que tiene
            if(lista==null|lista.isEmpty()){
                break;
            }
            hechos.addAll(lista);
            pagina++;
        }
        return hechos;
    }

    public Mono<DesastresDTO> getDesastreById(Long id){ //Esto lo agregue por la especificacion de la api/Y volverlo sincronico
        return webClient.
                get().
                uri("/desastres/{id}",id).
                retrieve().
                bodyToMono(DesastresDTO.class);
    }
}
