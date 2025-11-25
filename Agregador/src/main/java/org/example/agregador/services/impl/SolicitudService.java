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

        try{
            Hecho hecho = hechoRepository.findById(solicitudDTO.getHechoId())
                    .orElseThrow(() -> new NotFoundException("No se encontró la solicitud con ID: " + solicitudDTO.getHechoId()));

            Solicitud solicitud = new Solicitud(hecho, solicitudDTO.getDescripcion());

            if (!solicitud.descripcionValida()) {
                throw new ValidationException("La descripción de la solicitud no es válida");
            }

            boolean esSpam = false;
            try {
                esSpam = checkSpamApi(solicitud.getDescripcion());
            } catch (Exception ex) {
                logger.warn("SpamCheckAI falló, se guarda como Pendiente. {}", ex.getMessage());
            }

            solicitud.setEstado(esSpam ? Estado.Spam : Estado.Pendiente);

            //TODO: Corregir esto el nombreUsuario no esta en la BD porq solo se gaurda el ID, codigo Legacy?
            String nombreUsuario = solicitudDTO.getContribuyenteUsuario();
            if (nombreUsuario != null && !nombreUsuario.isBlank()) {
                try {
                    Persona denunciante = contribuyenteRepository.findByNombreUsuario(nombreUsuario);
                    if (denunciante == null) {
                        denunciante = new Persona();
                        denunciante.setNombreUsuario(nombreUsuario);
                    }
                    solicitud.setPersona(denunciante);
                } catch (Exception e) {
                    System.out.println("No se pudo asociar el usuario '" + nombreUsuario +
                            "' a la denuncia. Se guardará como anónima. Error: " + e.getMessage());
                }
            }

            solicitudRepository.save(solicitud);

            if (!esSpam) {
                hechoService.marcarHechoComoDenunciado(solicitudDTO.getHechoId());
            }

        } catch (Exception e) {
            throw new Exception("Error al guardar la denuncia: " + e.getMessage());
        }
    }

    private boolean checkSpamApi(String text) throws Exception {
        if (text == null || text.isBlank()) return false;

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
            throw new RuntimeException("SpamCheckAI status=" + resp.statusCode() + " body=" + resp.body());
        }

        JsonNode json = objectMapper.readTree(resp.body());

        if (json.has("spam")) return json.get("spam").asBoolean();
        if (json.has("content") && json.get("content").has("spam"))
            return json.get("content").get("spam").asBoolean();

        double score =
                json.path("spam_score").asDouble(
                        json.path("content").path("spam_score").asDouble(0.0));

        return score > 0.5;
    }

    public SolicitudOutputDTO getSolicitud(UUID denunciaID){

        Solicitud solicitud = solicitudRepository.findById(denunciaID)
                .orElseThrow(() -> new NotFoundException("No se encontró la solicitud con ID: " + denunciaID));

        return modelMapper.map(solicitud, SolicitudOutputDTO.class);
    }

    public List<SolicitudOutputDTO> solicitudesEstado(Estado estado){
        List<Solicitud> solicitudes = solicitudRepository.findAllByEstado(estado);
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
        List<Solicitud> solicitudes = solicitudRepository.findAll();
        List<SolicitudOutputDTO> aDevolver = new ArrayList<>();
        solicitudes.forEach(solicitud -> aDevolver.add(modelMapper.map(solicitud, SolicitudOutputDTO.class)));
        return aDevolver;
    }

    @Override
    @Transactional
    public void realizarCambioSobreSolicitud(UUID solicitudId, Estado nuevoEstado){
        Solicitud solicitud = solicitudRepository.findById(solicitudId).orElseThrow();
        solicitud.setEstado(nuevoEstado);
        solicitudRepository.saveAndFlush(solicitud);

        if (nuevoEstado == Estado.Aceptada) {

            System.out.println("Solicitud " + solicitudId + " aceptada. Borrando hecho asociado y sus solicitudes.");
            try{

                cambioDeEstadoRepository.deleteAllBySolicitud(solicitud);

                solicitudRepository.deleteAllByHecho(solicitud.getHecho());

                hechoService.eliminarHecho(solicitud.getHecho().getId());
            } catch (Exception e) {
                System.out.println("Error al borrar hecho, solicitud y sus cambios de estado " + solicitudId + ": " + e.getMessage());
            }


        }

    }

}