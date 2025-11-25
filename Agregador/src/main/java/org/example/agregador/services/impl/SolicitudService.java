package org.example.agregador.services.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.Transient;
import jakarta.transaction.Transactional;
import org.example.agregador.models.dtos.inputDTOs.SolicitudInputDTO;
import org.example.agregador.models.dtos.outputDTOs.SolicitudOutputDTO;
import org.example.agregador.models.entities.Estado;
import org.example.agregador.models.entities.Hecho;
import org.example.agregador.models.entities.Personas.Persona;
import org.example.agregador.models.entities.Personas.Rol;
import org.example.agregador.models.entities.Solicitud;
import org.example.agregador.models.repositories.ICambioDeEstadoRepository;
import org.example.agregador.models.repositories.IContribuyenteRepository;
import org.example.agregador.models.repositories.IHechoRepository;
import org.example.agregador.models.repositories.ISolicitudRepository;
import org.example.agregador.services.IHechoService;
import org.example.agregador.services.ISolicitudService;
import org.example.utils.ErrorHandler.gloabalExceptions.NotFoundException;
import org.example.utils.ErrorHandler.gloabalExceptions.ValidationException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Import(ModelMapperConfig.class)

@Service
public class SolicitudService implements ISolicitudService {


    private static final Logger logger = LoggerFactory.getLogger(SolicitudService.class);

    @Autowired private ISolicitudRepository solicitudRepository;
    @Autowired private IContribuyenteRepository contribuyenteRepository;
    @Autowired private IHechoRepository hechoRepository;
    @Autowired private IHechoService hechoService;
    @Autowired private ModelMapper modelMapper;
    @Autowired private ICambioDeEstadoRepository cambioDeEstadoRepository;

    @Autowired private ObjectMapper objectMapper;

    @Value("${spamcheck.apiKey}")
    private String spamApiKey;

    private static final HttpClient HTTP = HttpClient.newHttpClient();
    private static final String SPAMCHECK_URL = "https://api.spamcheck.ai/api/v1/spam/check";


    @Override
    public void cargarDenuncia(SolicitudInputDTO solicitudDTO) throws Exception {
        logger.info("Iniciando carga de nueva solicitud/denuncia para Hecho ID: {}", solicitudDTO.getHechoId());

        try{
            Hecho hecho = hechoRepository.findById(solicitudDTO.getHechoId())
                    .orElseThrow(() -> {
                        logger.error("Error al cargar denuncia: Hecho ID no encontrado: {}", solicitudDTO.getHechoId());
                        return new NotFoundException("No se encontró la solicitud con ID: " + solicitudDTO.getHechoId());
                    });

            Solicitud solicitud = new Solicitud(hecho, solicitudDTO.getDescripcion());

            if (!solicitud.descripcionValida()) {
                logger.error("Error al cargar denuncia: Descripción no válida.");
                throw new ValidationException("La descripción de la solicitud no es válida");
            }

            boolean esSpam = false;
            logger.debug("Verificando descripción con SpamCheckAI...");
            try {
                esSpam = checkSpamApi(solicitud.getDescripcion());
                logger.info("Resultado de SpamCheckAI: esSpam = {}", esSpam);
            } catch (Exception ex) {
                logger.warn("SpamCheckAI falló, se guarda como Pendiente. Mensaje: {}", ex.getMessage());
            }

            solicitud.setEstado(esSpam ? Estado.Spam : Estado.Pendiente);

            // TODO: Corregir esto el nombreUsuario no esta en la BD porq solo se gaurda el ID, codigo Legacy?
            String nombreUsuario = solicitudDTO.getContribuyenteUsuario();
            if (nombreUsuario != null && !nombreUsuario.isBlank()) {
                logger.debug("Intentando asociar Solicitud a usuario: '{}'", nombreUsuario);
                try {
                    Persona denunciante = contribuyenteRepository.findByNombreUsuario(nombreUsuario);
                    if (denunciante == null) {
                        denunciante = new Persona();
                        denunciante.setNombreUsuario(nombreUsuario);
                        logger.debug("Usuario no existente, creando Persona temporal para '{}'", nombreUsuario);
                    }
                    solicitud.setPersona(denunciante);
                    logger.debug("Usuario '{}' asociado a la solicitud.", nombreUsuario);
                } catch (Exception e) {
                    logger.error("No se pudo asociar el usuario '{}' a la denuncia. Se guardará como anónima. Error: {}", nombreUsuario, e.getMessage());
                    // System.out.println del código original, reemplazado por logger.error
                }
            } else {
                logger.debug("Solicitud cargada como anónima (sin nombreUsuario).");
            }

            solicitudRepository.save(solicitud);
            logger.info("Solicitud ID: {} guardada exitosamente con estado: {}", solicitud.getSolicitudId(), solicitud.getEstado());

            if (!esSpam) {
                hechoService.marcarHechoComoDenunciado(solicitudDTO.getHechoId());
                logger.debug("Hecho ID: {} marcado como denunciado.", solicitudDTO.getHechoId());
            }

        } catch (NotFoundException | ValidationException e) {
            logger.error("Error de negocio al cargar la denuncia: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("Error inesperado al cargar la denuncia para Hecho ID: {}. Error: {}", solicitudDTO.getHechoId(), e.getMessage(), e);
            throw new Exception("Error al guardar la denuncia: " + e.getMessage());
        }
    }

    private boolean checkSpamApi(String text) throws Exception {
        if (text == null || text.isBlank()) return false;
        logger.debug("Llamando a SpamCheckAI para verificar texto...");

        String payload = """
          {"body":{"content":%s}}
        """.formatted(objectMapper.writeValueAsString(text));

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(SPAMCHECK_URL))
                .header("Api-Key", spamApiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        HttpResponse<String> resp = HTTP.send(req, HttpResponse.BodyHandlers.ofString());

        if (resp.statusCode() / 100 != 2) {
            logger.error("Error en respuesta de SpamCheckAI. Status: {}, Body: {}", resp.statusCode(), resp.body());
            throw new RuntimeException("SpamCheckAI status=" + resp.statusCode() + " body=" + resp.body());
        }

        JsonNode json = objectMapper.readTree(resp.body());

        boolean isSpam = false;
        if (json.has("spam")) isSpam = json.get("spam").asBoolean();
        else if (json.has("content") && json.get("content").has("spam"))
            isSpam = json.get("content").get("spam").asBoolean();
        else {
            double score =
                    json.path("spam_score").asDouble(
                            json.path("content").path("spam_score").asDouble(0.0));
            isSpam = score > 0.5;
        }

        logger.debug("SpamCheckAI JSON parseado. Es spam: {}", isSpam);
        return isSpam;
    }

    public SolicitudOutputDTO getSolicitud(UUID denunciaID){
        logger.info("Buscando Solicitud por ID: {}", denunciaID);

        Solicitud solicitud = solicitudRepository.findById(denunciaID)
                .orElseThrow(() -> {
                    logger.warn("Solicitud ID: {} no encontrada.", denunciaID);
                    return new NotFoundException("No se encontró la solicitud con ID: " + denunciaID);
                });

        logger.info("Solicitud ID: {} encontrada y mapeada.", denunciaID);
        return modelMapper.map(solicitud, SolicitudOutputDTO.class);
    }

    public List<SolicitudOutputDTO> solicitudesEstado(Estado estado){
        logger.info("Buscando todas las Solicitudes con Estado: {}", estado);
        List<Solicitud> solicitudes = solicitudRepository.findAllByEstado(estado);
        logger.info("Se encontraron {} Solicitudes en estado: {}", solicitudes.size(), estado);

        return solicitudes.stream()
                .map(s -> {
                    SolicitudOutputDTO dto = new SolicitudOutputDTO();
                    dto.setSolicitudId(s.getSolicitudId());
                    dto.setDescripcion(s.getDescripcion());
                    dto.setEstado(s.getEstado());
                    dto.setFechaResolucion(s.getFechaResolucion());
                    dto.setHechoId(s.getHecho() != null ? s.getHecho().getId() : null);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<SolicitudOutputDTO> getAllSolicitudes(){
        logger.info("Buscando todas las Solicitudes.");
        List<Solicitud> solicitudes = solicitudRepository.findAll();
        logger.info("Se encontraron {} Solicitudes en total.", solicitudes.size());

        List<SolicitudOutputDTO> aDevolver = new ArrayList<>();
        solicitudes.forEach(solicitud -> aDevolver.add(modelMapper.map(solicitud, SolicitudOutputDTO.class)));
        return aDevolver;
    }

    @Override
    @Transactional
    public void realizarCambioSobreSolicitud(UUID solicitudId, Estado nuevoEstado){
        logger.info("Iniciando cambio de estado para Solicitud ID: {} a estado: {}", solicitudId, nuevoEstado);

        Solicitud solicitud = solicitudRepository.findById(solicitudId).orElseThrow(() -> {
            logger.error("Solicitud ID: {} no encontrada para cambio de estado.", solicitudId);
            return new NotFoundException("No se encontró la solicitud con ID: " + solicitudId);
        });

        solicitud.setEstado(nuevoEstado);
        solicitudRepository.saveAndFlush(solicitud);
        logger.info("Solicitud ID: {} actualizada a estado: {}", solicitudId, nuevoEstado);

        if (nuevoEstado == Estado.Aceptada) {
            logger.warn("Solicitud {} aceptada. Iniciando borrado de hecho asociado y solicitudes relacionadas.", solicitudId);
            // System.out.println del código original, reemplazado por logger.warn

            try{
                UUID hechoId = solicitud.getHecho().getId();

                logger.debug("Borrando cambios de estado asociados a Solicitud ID: {}", solicitudId);
                cambioDeEstadoRepository.deleteAllBySolicitud(solicitud);

                logger.debug("Borrando todas las Solicitudes asociadas al Hecho ID: {}", hechoId);
                solicitudRepository.deleteAllByHecho(solicitud.getHecho());

                logger.debug("Borrando Hecho ID: {}", hechoId);
                hechoService.eliminarHecho(hechoId);

                logger.info("Operación de borrado completa para Hecho ID: {} y Solicitudes relacionadas.", hechoId);
            } catch (Exception e) {
                logger.error("Error al borrar hecho, solicitud y sus cambios de estado para Solicitud {}. Error: {}", solicitudId, e.getMessage(), e);
                // System.out.println del código original, reemplazado por logger.error
            }
        } else {
            logger.info("El nuevo estado '{}' no requiere acciones de limpieza.", nuevoEstado);
        }
    }

}