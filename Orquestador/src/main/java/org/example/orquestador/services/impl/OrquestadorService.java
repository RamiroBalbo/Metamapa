package org.example.orquestador.services.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.persistence.EntityManagerFactory;
import org.example.orquestador.controllers.OrquestadorController;
import org.example.orquestador.exceptions.NotFoundException;
import org.example.orquestador.models.dto.*;
import org.example.orquestador.models.entities.Estado;
import org.example.orquestador.models.entities.AlgoritmosConsenso;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.example.orquestador.models.entities.consenso.AlgoritmoDeConsenso;
import org.example.orquestador.models.graphql.*;
import org.example.orquestador.models.repositories.UsuarioRepository;
import org.example.orquestador.services.IOrquestadorService;
import org.example.orquestador.utils.MultipartFileResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.reactive.function.client.WebClientCustomizer;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;


import java.io.IOException;
import java.util.*;

@Service
public class OrquestadorService implements IOrquestadorService {

    private final WebClient webClientAgr;
    private final WebClient webClientDin;
    private final WebClient webClientEst;
    private final WebClient webClientMulti;

    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private GraphQLQueryFactory queryFactory;
    @Qualifier("entityManagerFactory")
    @Autowired
    private FactoryBean<EntityManagerFactory> factoryBean;

    private static final Logger logger = LoggerFactory.getLogger(OrquestadorService.class);

    public OrquestadorService(
            WebClient.Builder webClientBuilder,
            UsuarioRepository usuarioRepository,
            @Value("${agregador.url}") String agregadorUrl,
            @Value("${dinamica.url}") String dinamicaUrl,
            @Value("${estatica.url}") String estaticaUrl,
            @Value("${multimedia.url}") String multimediaUrl
    ) {
        this.usuarioRepository = usuarioRepository;

        this.webClientAgr = webClientBuilder.baseUrl(agregadorUrl).build();
        this.webClientDin = webClientBuilder.baseUrl(dinamicaUrl).build();
        this.webClientEst = webClientBuilder.baseUrl(estaticaUrl).build();
        this.webClientMulti = webClientBuilder.baseUrl(multimediaUrl).build();
    }

    // TODO: Ver los block, por los temas de asincronismo. Ademas ver lo que dijo rama de los dto con mayus

    @Override
    public PageResponseDTO<ColeccionDTO> obtenerColeccionesDisponibles(String titulo, int page, int size) {

        String query = queryFactory.buildColeccionesQuery(titulo, page, size);


        GraphQLColeccionesDTO response = webClientAgr.post()
                .uri("/graphql")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of("query", query))
                .retrieve()
                .bodyToMono(GraphQLColeccionesDTO.class)
                .block();

        if (response != null && response.getData() != null && response.getData().getColecciones() != null) {
            return response.getData().getColecciones();
        }

        return new PageResponseDTO<>();
    }

    @Override
    public List<CategoriaDTO> getAllCategorias(){
        return webClientAgr.get().uri("/categorias").retrieve().bodyToFlux(CategoriaDTO.class).collectList().block();
    }

    @Override
    public CategoriaDTO obtenerCategoria(UUID id){
        return webClientAgr.get().uri(uriBuilder -> uriBuilder
                .path("/categorias/{id}")
                .build(id)).retrieve().bodyToMono(CategoriaDTO.class).block();
    }

    public List<String> obtenerProvincias() {
        return List.of(Objects.requireNonNull(webClientAgr.get().uri("/ubicaciones/provincias")
                .retrieve().bodyToMono(String[].class).block()));
    }

    public List<String> obtenerMunicipios(String provincia) {
        return List.of(Objects.requireNonNull(webClientAgr.get().uri(uriBuilder -> uriBuilder
                        .path("/ubicaciones/provincia/municipios")
                        .queryParam("provincia", provincia).build())
                .retrieve().bodyToMono(String[].class).block()));
    }

    public List<String> obtenerCiudades(String municipio) {
        return List.of(Objects.requireNonNull(webClientAgr.get().uri(uriBuilder -> uriBuilder
                        .path("/ubicaciones/municipio/ciudades")
                        .queryParam("municipio", municipio).build())
                .retrieve().bodyToMono(String[].class).block()));
    }

    @Override
    public ColeccionDTO obtenerColeccion(UUID coleccionId){

        try{
            String query = queryFactory.buildColeccionQuery(coleccionId);

            GraphQLColeccionDTO response = webClientAgr.post()
                    .uri("/graphql")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("query", query))
                    .retrieve()
                    .bodyToMono(GraphQLColeccionDTO.class)
                    .block();

            if (response != null && response.getData() != null) {
                return response.getData().getColeccion();
            } else {
                return null;
            }
        }catch (Exception e){
            System.err.println(e.getMessage());
        }
        return null;
    }


    public PageResponseDTO<HechoDTO> obtenerColeccionFiltrada(UUID coleccionId, ColeccionFiltradaRequest filtros) {

        try {
            String query = queryFactory.buildColeccionFiltradaQuery(coleccionId, filtros);

            GraphQLColeccionFiltradaDTO response = webClientAgr.post()
                    .uri("/graphql")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("query", query))
                    .retrieve()
                    .bodyToMono(GraphQLColeccionFiltradaDTO.class)
                    .block();

            if (response != null && response.getErrors() != null && !response.getErrors().isEmpty()) {
                System.err.println("ERROR DE GRAPHQL EN AGREGADOR:");
                response.getErrors().forEach(e -> System.err.println(" - " + e.getMessage()));
            }

            if (response != null && response.getData() != null && response.getData().getHechosFiltrados() != null) {
                return response.getData().getHechosFiltrados();
            }

        } catch (WebClientResponseException e) {
            System.err.println("ERROR DE CONEXIÓN/HTTP: " + e.getResponseBodyAsString());
        }

        System.out.println("La respuesta de GraphQL vino vacía o nula.");
        return new PageResponseDTO<>();
    }

    @Override
    public List<HechoDTO> modoNavegacion(UUID coleccionId, AlgoritmosConsenso algoritmosConsenso) {
        return webClientAgr.get().uri(uriBuilder -> uriBuilder.path("/colecciones/{coleccionId}/navegacion").
                queryParam("navegacion", algoritmosConsenso).build(coleccionId)).retrieve().bodyToFlux(HechoDTO.class).collectList() // convierte Flux en Mono<List<ColeccionDTO>>
                .block();
    }

    @Override
    public HechoDTO obtenerHecho(UUID hechoId) {
        return webClientAgr.get().uri(uriBuilder -> uriBuilder
                .path("/hechos/{hechoId}")
                .build(hechoId)).retrieve().bodyToMono(HechoDTO.class).block();
    }

    @Override
    public PageResponseDTO<HechoMapaDTO> obtenerHechosMapa(int page, int size) {
        String uri = UriComponentsBuilder.fromPath("/hechos/hechosMapa")
                .queryParam("page", page)
                .queryParam("size", size)
                .toUriString();

        return webClientAgr.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponseDTO<HechoMapaDTO>>() {
                })
                .block();
    }

    @Override
    public List<ColeccionDTO> getColeccionesDestacadas() {

        String query = queryFactory.buildDestacadasQuery(0, 6);

        try {
            GraphQLDestacadasDTO response = webClientAgr.post()
                    .uri("/graphql")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("query", query))
                    .retrieve()
                    .bodyToMono(GraphQLDestacadasDTO.class)
                    .block();

            if (response != null && response.getData() != null && response.getData().getColeccionesDestacadas() != null) {


                return response.getData().getColeccionesDestacadas().stream()
                        .map(item -> {
                            ColeccionDTO dto = new ColeccionDTO();
                            dto.setIdColeccion(item.getIdColeccion());
                            dto.setTituloColeccion(item.getTituloColeccion());
                            dto.setDescripcionColeccion(item.getDescripcionColeccion());
                            dto.setAlgoritmoDeConsenso(
                                    item.getAlgoritmoDeConsenso() != null ? AlgoritmosConsenso.valueOf(item.getAlgoritmoDeConsenso()) : null
                            );

                            if (item.getHechos() != null && item.getHechos().getContent() != null) {
                                dto.setHechos(item.getHechos().getContent());
                            } else {
                                dto.setHechos(Collections.emptyList());
                            }

                            return dto;
                        })
                        .toList();
            }

        } catch (Exception e) {
            System.err.println("Error al obtener destacadas GraphQL: " + e.getMessage());
        }

        return Collections.emptyList();
    }

    @Override
    public UUID subirHecho(String username,HechoDTO hechoDTO){
        UsuarioDTO userDto = null;
        if (username != null) {
            Usuario usuario = usuarioRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
            userDto = UsuarioDTO.fromEntity(usuario);
        }
        HechoDinamicaDTO hechoDin = hechoToHechoDin(hechoDTO, userDto);
        logger.debug("Subiendo un hecho dinamico: {}", hechoDin);

        try {
            long startTime = System.currentTimeMillis();
            UUID hechoId = webClientDin.post()
                    .uri("/hechos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(hechoDin)
                    .retrieve()
                    .bodyToMono(UUID.class)
                    .block();
            long endTime= System.currentTimeMillis();
            logger.info("Recibido id {} del servicio dinamico. Tiempo de respuesta: {} ms", hechoId, endTime-startTime);
            return hechoId;

        } catch (WebClientResponseException ex) {
            if (ex.getStatusCode().is4xxClientError()) {
                logger.error("Error del modulo dinamico Status: {} - Body: {}", ex.getStatusCode(), ex.getResponseBodyAsString(),ex);
                throw new RuntimeException("Error del módulo dinámico (" + ex.getStatusCode() + "): " + ex.getResponseBodyAsString(), ex);
            }
            logger.error("Error de comunicacion con modulo dinamico.", ex);
            throw new RuntimeException("Error en comunicación con módulo dinámico.", ex);
        }
    }

    private UbicacionDinamicaDTO hechoToUbiDin (HechoDTO hechoDTO){
        UbicacionDinamicaDTO ubi = new UbicacionDinamicaDTO();
        ubi.setAltura(hechoDTO.getAltura());
        ubi.setCiudad(hechoDTO.getCiudad());
        ubi.setCalle(hechoDTO.getCalle());
        ubi.setProvincia(hechoDTO.getProvincia());
        ubi.setMunicipio(hechoDTO.getMunicipio());

        return ubi;
    }

    private HechoDinamicaDTO hechoToHechoDin (HechoDTO hechoDTO, UsuarioDTO userDTO){
        HechoDinamicaDTO hecho = new HechoDinamicaDTO();
        hecho.setTitulo(hechoDTO.getTitulo());
        hecho.setDescripcion(hechoDTO.getDescripcion());
        hecho.setFechaDelAcontecimiento(hechoDTO.getFechaDelAcontecimiento());
        hecho.setMultimediaPaths(hechoDTO.getMultimedia());
        hecho.setUbicacion(hechoToUbiDin(hechoDTO));
        hecho.setContribuyente(userDTO);
        hecho.setCategoria(hechoDTO.getCategoria().getNombre());
        hecho.setMultimediaPaths(hechoDTO.getMultimediaPaths());

        return hecho;
    }

    @Override
    public HechoDTO editarHecho(UUID hechoId, HechoDTO hechoDTO, String nombre){
        Usuario user = usuarioRepository.findByUsername(nombre).orElseThrow();
        UUID userId = user.getUsuarioId();
        long startTime = System.currentTimeMillis();
        logger.info("Solicitud de edicion de hecho, id: {}, Usuario id: {}", hechoId, userId);
        try {
            HechoDTO resultado = webClientAgr.put().uri(uriBuilder -> uriBuilder.
                            path("/hechos/{id}")
                            .queryParam("userId", userId)
                            .build(hechoId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(hechoDTO).retrieve().bodyToMono(HechoDTO.class).block();
            long endTime = System.currentTimeMillis()-startTime;
            logger.info("Hecho id: {} editado correctamente. Tiempo: {}", hechoId, endTime);
            return resultado;
        }catch(WebClientResponseException e){
            logger.error("Error al editar hecho ID: {}. Status: {} - Body: {}",hechoId,e.getStatusCode(),
                    e.getResponseBodyAsString());
            throw new RuntimeException("Error al editar el hecho en el agregador", e);
        }catch(Exception e){
            logger.error("Error inesperado al editar Hecho ID: {}", hechoId,e);
            throw e;
        }
    }

    @Override
    public void eliminarHecho(UUID hechoId,String username){
        logger.info("Solicitud de eliminacion de Hecho ID: {}. Solicitado por Administrador: {}", hechoId,username);
        long startTime = System.currentTimeMillis();
        try {
            webClientAgr.delete().uri(uriBuilder -> uriBuilder
                    .path("/hechos/{hechoId}")
                    .build(hechoId)).retrieve().bodyToMono(Void.class).block();
            long endTime = System.currentTimeMillis()-startTime;
            logger.info("Hecho ID: {} eliminado correctamente. Tiempo: {}", hechoId, endTime);
        }catch(WebClientResponseException e){
            logger.error("Error al eliminar Hecho ID: {}. Status: {} - Body: {}", hechoId,e.getStatusCode(),e.getResponseBodyAsString());
            throw new RuntimeException("Error al eliminar el Hecho",e);
        }
    }

    @Override
    public PageResponseDTO<HechoDTO> getMisHechos(String nombre, int page, int size) {
        Usuario user = usuarioRepository.findByUsername(nombre)
                .orElseThrow();
        UUID contribuyenteId = user.getUsuarioId();

        String uri = UriComponentsBuilder.fromPath("/hechos/historial/{contribuyenteId}")
                .queryParam("page", page)
                .queryParam("size", size)
                .buildAndExpand(contribuyenteId)
                .toUriString();

        return webClientAgr.get()
                .uri(uri)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<PageResponseDTO<HechoDTO>>() {})
                .block();
    }

    @Override
    public ColeccionDTO subirColeccion(ColeccionDTO coleccion, String username) {
        logger.info("Iniciando creacion de nueva Coleccion: {}. Creada por Administrador: {}", coleccion.getTituloColeccion(), username);

        List<FiltroRequestDTO> filtros = parseFiltrosJson(coleccion.getFiltrosJson());
        coleccion.setFiltrosDePertenencia(filtros);

        ColeccionInputDTO body = mapToInput(coleccion);
        long startTime = System.currentTimeMillis();
        try {
            ColeccionDTO resultado = webClientAgr.post()
                    .uri("/colecciones")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(ColeccionDTO.class)
                    .block();
            long endTime = System.currentTimeMillis()-startTime;
            logger.info("Coleccion creada exitosamente. Id: {}. Tiempo: {}", resultado.getIdColeccion(), endTime);
            return resultado;
        } catch (WebClientResponseException e) {
            logger.error("Error al crear coleccion en agregador: Status: {} - Body: {} ",e.getStatusCode(),e.getResponseBodyAsString());
            throw new RuntimeException("Error al crear la colección", e);
        }
    }

    @Override
    public ColeccionDTO editarColeccion(UUID coleccionId, ColeccionDTO coleccionDTO, String nombre) {
        Usuario usuario = usuarioRepository.findByUsername(nombre).orElseThrow();
        logger.info("Usuario Id {} editando coleccion ID: {}", usuario.getUsuarioId(),coleccionId);

        List<FiltroRequestDTO> filtros = parseFiltrosJson(coleccionDTO.getFiltrosJson());
        coleccionDTO.setFiltrosDePertenencia(filtros);

        ColeccionInputDTO body = mapToInput(coleccionDTO);

        long startTime = System.currentTimeMillis();

        try {
            webClientAgr.put()
                    .uri("/colecciones/{id}", coleccionId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve()
                    .toBodilessEntity()
                    .block();
            long endTime = System.currentTimeMillis()-startTime;
            logger.info("Coleccion ID: {} actualizada correctamente. Tiempo: {}", coleccionId, endTime);

            return obtenerColeccion(coleccionId);

        } catch (WebClientResponseException e) {
            logger.error("Error al editar coleccion en agregador: Status: {} - Body: {}"
                    ,e.getStatusCode(),e.getResponseBodyAsString());
            throw new RuntimeException("Error al editar la colección con ID " + coleccionId, e);
        } catch (Exception e) {
            logger.error("Error inesperado al editar la coleccion con id {}: {}", coleccionId,e.getMessage());
            throw new RuntimeException("Error al editar la colección con ID " + coleccionId, e);
        }
    }

    @Override
    public void solicitarEliminacion(SolicitudDTO solicitud) {
        logger.info("Iniciando solicitud de eliminación para Hecho ID: {} por Contribuyente: {}",
                solicitud.getHechoId(), solicitud.getContribuyenteUsuario());

        SolicitudInputDTO newSoli = new SolicitudInputDTO();
        newSoli.setDescripcion(solicitud.getDescripcion());
        newSoli.setHechoId(solicitud.getHechoId());
        newSoli.setContribuyenteUsuario(solicitud.getContribuyenteUsuario());

        if (solicitud.getContribuyenteUsuario() != null) {
            Usuario usuario = usuarioRepository.findByUsername(solicitud.getContribuyenteUsuario())
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + solicitud.getContribuyenteUsuario()));
            newSoli.setContribuyenteId(usuario.getUsuarioId());
        }

        long startTime = System.currentTimeMillis();

        try {
            webClientAgr.post()
                    .uri("/solicitudes/nueva")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(newSoli)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, clientResponse ->
                            clientResponse.bodyToMono(String.class).flatMap(errorBody -> {
                                logger.error("Error del Agregador ({}): {}", clientResponse.statusCode(), errorBody);

                                return Mono.error(new WebClientResponseException(
                                        errorBody,
                                        clientResponse.statusCode().value(),
                                        clientResponse.statusCode().toString(),
                                        clientResponse.headers().asHttpHeaders(),
                                        errorBody.getBytes(),
                                        null
                                ));
                            })
                    )
                    .bodyToMono(Void.class)
                    .block();

            long endTime = System.currentTimeMillis() - startTime;
            logger.info("Solicitud de eliminación creada correctamente. Tiempo Agregador: {} ms", endTime);

        } catch (WebClientResponseException e) {
            throw e;
        } catch (Exception e) {
            logger.error("Fallo inesperado al procesar solicitud de eliminación", e);
            throw new RuntimeException("Error interno al conectar con el servicio de denuncias.", e);
        }
    }

    @Override
    public void eliminarColeccion(UUID coleccionId, String username) {

        logger.info("Solicitando la eliminacion de Coleccion ID: {}. Solicitado por Administrador: {}", coleccionId,username);
        long startTime = System.currentTimeMillis();
        webClientAgr.delete()
                .uri(uriBuilder -> uriBuilder
                        .path("/colecciones/{coleccionId}")
                        .build(coleccionId))
                .retrieve()
                .onStatus(status -> status.is4xxClientError(), clientResponse -> {
                    if (clientResponse.statusCode().value() == 404) {
                        logger.warn("Coleccion no encontrada ID: {} inexistente", coleccionId);
                        return Mono.error(new NotFoundException(coleccionId.toString(), "Colección no encontrada en el Agregador."));
                    }
                    return clientResponse.bodyToMono(String.class)
                            .flatMap(errorBody -> {
                                logger.error("Error 4xx al intentar eliminar Coleccion ID: {} - Body:{}", coleccionId,errorBody);
                                if (errorBody != null && errorBody.contains("El nombre de la colección es obligatorio")) {
                                    return Mono.error(new RuntimeException("Fallo en la eliminación. El Agregador devolvió un error de validación inesperado."));
                                }
                                return Mono.error(new RuntimeException("Error en la eliminación del Agregador: " + errorBody));
                            });
                })
                .onStatus(HttpStatusCode::is5xxServerError, clientResponse -> {
                    logger.error("Error 5xx al intentar eliminar Coleccion ID: {}. Error interno", coleccionId);
                    return Mono.error(new RuntimeException("Error interno del servidor del Agregador."));
                })
                .bodyToMono(Void.class)
                .block();
        long endTime = System.currentTimeMillis()-startTime;
        logger.info("Coleccion ID: {} eliminada correctamente. Tiempo: {}", coleccionId,endTime);
    }

    @Override
    public void realizarCambioSobreEstado(UUID solicitudId, Estado estado, String username){
        logger.info("Cambiando estado de Solicitud ID: {} a {}. Solicitado por Administrador: {}", solicitudId, estado,username);
        long startTime = System.currentTimeMillis();
        try {
            webClientAgr.put().uri(uriBuilder -> uriBuilder
                            .path("/solicitudes/{solicitudId}")
                            .build(solicitudId)).contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(estado).retrieve().bodyToMono(Void.class).block();
            long duration = System.currentTimeMillis() - startTime;
            logger.info("Estado de solicitud actualizado correctamente. Tiempo: {} ms", duration);
        }catch (WebClientResponseException e) {
        logger.error("Error al cambiar estado de solicitud en Agregador. Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
        throw new RuntimeException("Error en Agregador al cambiar estado", e);
        }
    }


    @Override
    public void importarFuente(ArchivoDTO dto, String username) throws IOException {
        logger.info("Iniciando importación de fuente estática: {}. Subido por Administrador: {}", dto.getNombreArchivo(), username);
        long startTime = System.currentTimeMillis();

        byte[] bytes = Base64.getDecoder().decode(dto.getContenido());

        MultipartFile archivo = new MockMultipartFile(
                dto.getNombreArchivo(),
                dto.getNombreArchivo(),
                null,
                bytes);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("archivo", new MultipartFileResource(archivo));
        body.add("formato", dto.getFormato().name());

        try {
            webClientEst.put()
                    .uri("/fuenteEstatica")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(body))
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            long duration = System.currentTimeMillis() - startTime;
            logger.info("Fuente importada exitosamente en Servicio Estático. Tiempo: {} ms", duration);

        } catch (WebClientResponseException e) {
            logger.error("Error al importar fuente en Servicio Estático. Status: {}", e.getStatusCode());
            throw new RuntimeException("Fallo al importar fuente estática", e);
        }
    }

    @Override
    public ColeccionDTO configurarAlgoritmo(UUID coleccionId, AlgoritmoDeConsenso algoritmo, String username) {
        logger.info("Configurando algoritmo {} para colección ID: {}. Solicitado por Administrador: {}", algoritmo, coleccionId,username);
        long startTime = System.currentTimeMillis();

        try {
            ColeccionDTO result = webClientAgr.put()
                    .uri(uriBuilder -> uriBuilder
                            .path("/colecciones/{id}/algoritmo")
                            .queryParam("tipoAlgoritmo", algoritmo.name())
                            .build(coleccionId))
                    .retrieve()
                    .bodyToMono(ColeccionDTO.class)
                    .block();

            long endTime = System.currentTimeMillis() - startTime;
            logger.info("Algoritmo configurado correctamente. Tiempo: {} ms", endTime);
            return result;

        } catch (WebClientResponseException e) {
            logger.error("Error al configurar algoritmo en Agregador: {}", e.getResponseBodyAsString());
            throw e;
        }
    }

    @Override
    public List<SolicitudDTO> obtenerSolicitudesPendientes(Estado estado){
        if(estado==Estado.Todos){
            return webClientAgr.get().uri("/solicitudes").retrieve().bodyToFlux(SolicitudDTO.class).collectList().block();
        }

        return webClientAgr.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/solicitudes/porEstado")
                        .queryParam("estado", estado.name())
                        .build())
                .retrieve()
                .bodyToFlux(SolicitudDTO.class)
                .collectList()
                .block();

    }

    @Override
    public void realizarCambioSobreHecho(CambioDeHechoDTO dto, String username){
        logger.info("Realizando cambio sobre Hecho ID: {}. Realizado por: {}", dto.getHechoId(), username);
        long startTime = System.currentTimeMillis();

        try {
            webClientAgr.put().uri("/hechos/realizarCambio")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(dto)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

            long endTime = System.currentTimeMillis() - startTime;
            logger.info("Cambio sobre hecho aplicado correctamente en Agregador. Tiempo: {} ms", endTime);

        } catch (WebClientResponseException e) {
            logger.error("Error al realizar cambio sobre hecho en Agregador. Status: {}", e.getStatusCode());
            throw new RuntimeException("Error en Agregador al moderar hecho", e);
        }
    }

    @Override
    public PageResponseDTO<HechoDTO> obtenerHechosPaginados(int page,int size){
        return webClientAgr.get().uri("/hechos/paginados?page=" +page+"&size="+size).retrieve().
                bodyToMono(new ParameterizedTypeReference<PageResponseDTO<HechoDTO>>() {}).block();
    }

    @Override
    public List<HechoDTO> obtenerHechosContribuyentes(){
        return webClientDin.get().uri("/hechos").retrieve().bodyToFlux(HechoDTO.class).collectList().block();
    }

    @Override
    public UsuarioDTO findByIdUsuario(UUID id){
        Usuario usuario = usuarioRepository.findById(id).orElseThrow();
        return UsuarioDTO.fromEntity(usuario);
    }


    private ColeccionInputDTO mapToInput(ColeccionDTO dto) {
        ColeccionInputDTO input = new ColeccionInputDTO();

        input.setTituloColeccion(dto.getTituloColeccion());
        input.setDescripcionColeccion(dto.getDescripcionColeccion());

        input.setAlgoritmoDeConsenso(
                dto.getAlgoritmoDeConsenso() != null
                        ? dto.getAlgoritmoDeConsenso().name()  // Ej: "SIN_ALGORITMO"
                        : null
        );

        input.setHechos(dto.getHechos());

        List<FiltroRequestDTO> filtros = dto.getFiltrosDePertenencia();

        if ((filtros == null || filtros.isEmpty())
                && dto.getFiltrosJson() != null
                && !dto.getFiltrosJson().isBlank()) {

            filtros = parseFiltrosJson(dto.getFiltrosJson());
            dto.setFiltrosDePertenencia(filtros);
        }

        input.setFiltros(filtros);

        return input;
    }

    @Override
    public List<String> subirArchivosMultimedia(List<MultipartFile> files) {
        System.out.println("Subiendo archivos multimedia..." + files.size() + " archivos ej: " + files.get(0).getName() + " - " + files.get(0).getContentType() + " - " + files.get(0).getSize() + " bytes");

        List<MultipartFile> validFiles = files.stream()
                .filter(file -> file != null && !file.isEmpty())
                .toList();

        if (validFiles.isEmpty()) {
            return Collections.emptyList();
        }


        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        try {
            for (MultipartFile file : validFiles) {
                body.add("file", new MultipartFileResource(file));
            }
        } catch (IOException e) {
            throw new RuntimeException("Error al leer archivos multimedia", e);
        }

        System.out.println("Subiendo archivos multimedia a multimedia proxy...");
        return webClientMulti.post()
                .uri("/multimedia")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(body))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<String>>() {})
                .block();
    }

    private List<FiltroRequestDTO> parseFiltrosJson(String filtrosJson) {
        if (filtrosJson == null || filtrosJson.isBlank()) {
            return Collections.emptyList();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            return mapper.readValue(
                    filtrosJson,
                    new TypeReference<List<FiltroRequestDTO>>() {}
            );
        } catch (Exception e) {
            throw new RuntimeException("Error al parsear filtrosJson de la colección", e);
        }
    }

    private String serializarFiltros(List<FiltroRequestDTO> filtros) {
        if (filtros == null || filtros.isEmpty()) {
            return null;
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            return mapper.writeValueAsString(filtros);
        } catch (Exception e) {
            throw new RuntimeException("Error al serializar filtrosDePertenencia a filtrosJson", e);
        }
    }

}

