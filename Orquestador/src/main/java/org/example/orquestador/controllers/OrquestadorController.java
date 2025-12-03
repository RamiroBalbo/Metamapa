package org.example.orquestador.controllers;

import org.example.orquestador.models.dto.*;
import org.example.orquestador.models.entities.Estado;
import org.example.orquestador.models.entities.AlgoritmosConsenso;
import org.example.orquestador.models.entities.consenso.AlgoritmoDeConsenso;
import org.example.orquestador.services.IOrquestadorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "http://metamapa.ddns.net:8085")
public class OrquestadorController {

    private static final Logger logger = LoggerFactory.getLogger(OrquestadorController.class);

    @Autowired
    private final IOrquestadorService orquestadorService;

    public OrquestadorController(IOrquestadorService orquestadorService) {
        this.orquestadorService = orquestadorService;
    }

    //-----ACCESO PUBLICO-----

    @GetMapping("/colecciones")
    public ResponseEntity<PageResponseDTO<ColeccionDTO>> obtenerColeccionesDisponibles(@RequestParam(defaultValue = "0") int page,
                                                                                       @RequestParam(defaultValue = "10") int size,
                                                                                       @RequestParam(required = false) String titulo){
        PageResponseDTO<ColeccionDTO> resultado = orquestadorService.obtenerColeccionesDisponibles( titulo,page,size);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/colecciones/{coleccionId}")
    public ColeccionDTO obtenerColeccion(@PathVariable UUID coleccionId) {
        return orquestadorService.obtenerColeccion(coleccionId);
    }

    @GetMapping("/colecciones/filtradas/{coleccionId}")
    public ResponseEntity<PageResponseDTO<HechoDTO>> obtenerColeccionesFiltradas(
        @PathVariable UUID coleccionId,
        @ModelAttribute ColeccionFiltradaRequest filtros ) {

        PageResponseDTO<HechoDTO> hechos = orquestadorService.obtenerColeccionFiltrada(
            coleccionId, filtros);
        return ResponseEntity.ok(hechos);
    }

    @GetMapping("/hechos/paginados")
    public ResponseEntity<PageResponseDTO<HechoDTO>> obtenerHechosPaginados(@RequestParam(defaultValue = "0") int page,
                                                                            @RequestParam(defaultValue = "10") int size){
        PageResponseDTO<HechoDTO> resultado = orquestadorService.obtenerHechosPaginados(page,size);
        return ResponseEntity.ok(resultado);
    }


    @GetMapping("/colecciones/{coleccionId}/navegacion")
    public List<HechoDTO> modoNavegacion(@PathVariable UUID coleccionId,@RequestParam AlgoritmosConsenso algoritmosConsenso){ // deberia ser a partir de una coleccion y devuelve hechos
        return orquestadorService.modoNavegacion(coleccionId, algoritmosConsenso);
    }//TODO: ESTE METODO CREO QUE NO SE USA MAS, LA LOGICA SE FUE PARA obtenerColeccionesFiltradas


    @GetMapping("/hechos/{hechoId}")
    public HechoDTO obtenerHecho(@PathVariable UUID hechoId){
        HechoDTO dto = orquestadorService.obtenerHecho(hechoId);

        return dto;
    }

    @GetMapping(value = "/hechosMapa", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PageResponseDTO<HechoMapaDTO>> obtenerHechosMapaPaginados(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponseDTO<HechoMapaDTO> resultado = orquestadorService.obtenerHechosMapa(page, size);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/colecciones/destacadas")
    public List<ColeccionDTO> obtenerDestacadas(){

        return orquestadorService.getColeccionesDestacadas();
    }


    @PostMapping("/hechos/solicitud/{hechoId}")
    public ResponseEntity<?> solicitudEliminacion(@RequestBody SolicitudDTO solicitud){ // TODO: Hacer input output en todo
        try{
            orquestadorService.solicitarEliminacion(solicitud);
            return ResponseEntity.ok().build();
        } catch (WebClientResponseException e) {
            String mensajeErrorBackend = e.getResponseBodyAsString();
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("message", mensajeErrorBackend));

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Error interno: " + e.getMessage()));
        }
    }

    @GetMapping("/categorias")
    public List<CategoriaDTO> obtenerCategorias(){
        return orquestadorService.getAllCategorias();
    }

    @GetMapping("/categorias/{categoriaId}")
    public CategoriaDTO obtenerCategoria(@PathVariable UUID categoriaId){
        return orquestadorService.obtenerCategoria(categoriaId);
    }

    @GetMapping("/ubicaciones/provincias")
    public List<String> getProvincias() {
        return orquestadorService.obtenerProvincias();
    }

    @GetMapping("/ubicaciones/provincia/municipios")
    public List<String> getMunicipios(@RequestParam String provincia) {
        return orquestadorService.obtenerMunicipios(provincia);
    }

    @GetMapping("/ubicaciones/municipio/ciudades")
    public List<String> getCiudades(@RequestParam String municipio) {
        return orquestadorService.obtenerCiudades(municipio);
    }

    @PostMapping("/hechos")
    public ResponseEntity<UUID> subirHecho(@RequestBody HechoDTO hechoDTO, Authentication auth){
        String username = null;
        if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
            username = auth.getName();
            logger.info("Solicitud de subida de un hecho de usuario:{}",username);
        }
        UUID hechoId = orquestadorService.subirHecho(username,hechoDTO);
        return new ResponseEntity<>(hechoId, HttpStatus.CREATED);
    }

    //-------Acceso restringido a contribuyente y admn -----

    @PutMapping("/hechos/{hechoId}")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE_REGISTRADO','ADMINISTRADOR')")
    public HechoDTO editarHecho(@PathVariable UUID hechoId, @RequestBody HechoDTO hechoDTO, Authentication auth){
        String nombre = auth.getName();
        logger.info("Solicitud de edicion de un hecho de usuario:{}",nombre);
        return orquestadorService.editarHecho(hechoId,hechoDTO, nombre);
    }

    @GetMapping("/hechos/misHechos")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE_REGISTRADO','CONTRIBUYENTE_ANONIMO','ADMINISTRADOR')") //Se puede cambiar a solo registrado
    public ResponseEntity<PageResponseDTO<HechoDTO>> getMisHechos(Authentication auth,@RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "10") int size){
        String nombre = auth.getName();
        PageResponseDTO<HechoDTO> hechos = orquestadorService.getMisHechos(nombre,page,size);
        return ResponseEntity.ok(hechos);
    }

    //------Acceso restringido a admin----
    @DeleteMapping("/hechos/{hechoId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void deleteHecho(@PathVariable UUID hechoId,Authentication auth) {
        logger.info("Solicitud de eliminacion de un hecho de usuario:{}",auth.getName());
        orquestadorService.eliminarHecho(hechoId, auth.getName());}

    @PostMapping("/colecciones")
    @PreAuthorize("hasRole('ADMINISTRADOR')") // capaz no hace falta el permiso
    public ColeccionDTO subirColeccion(@RequestBody ColeccionDTO coleccionDTO, Authentication auth){
        logger.info("Solicitud de subida de una coleccion de usuario:{}",auth.getName());
        return orquestadorService.subirColeccion(coleccionDTO,auth.getName());
    }

    @PostMapping("/colecciones/{coleccionId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ColeccionDTO editarColeccion(@PathVariable UUID coleccionId,@RequestBody ColeccionDTO coleccionDTO,Authentication auth){
        String nombre = auth.getName();
        logger.info("Solicitud de edicion de una coleccion de usuario:{}",nombre);
        return orquestadorService.editarColeccion(coleccionId,coleccionDTO,nombre);
    } //TODO: Ver lo de persona id

    @DeleteMapping("/colecciones/{coleccionId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminarColeccion(@PathVariable UUID coleccionId, Authentication auth){
        try {
            orquestadorService.eliminarColeccion(coleccionId, auth.getName());
        } catch (Exception e) {
            logger.error("Error al eliminar coleccion de id: {}. Causa: {}", coleccionId, e.getMessage(),e);
            throw new RuntimeException("Error al eliminar la colección con ID " + coleccionId, e);
        }
    }

    @PutMapping("/colecciones/solicitudes/{solicitudId}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void realizarCambioSolicitud(@PathVariable UUID solicitudId,@RequestBody Estado estado, Authentication auth){
        orquestadorService.realizarCambioSobreEstado(solicitudId,estado, auth.getName());
    }

    @PutMapping("/{coleccionId}/algoritmo")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ColeccionDTO configurarAlgoritmo(
            @PathVariable UUID coleccionId,
            @RequestParam AlgoritmoDeConsenso tipoAlgoritmo, Authentication auth
    ) {
        return orquestadorService.configurarAlgoritmo(coleccionId,tipoAlgoritmo, auth.getName());
    }

    @PostMapping("/fuente")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void importarFuente(@RequestBody ArchivoDTO archivoDto, Authentication auth) throws IOException { // TODO: Rev, lo puse por intellij, ni idea
        orquestadorService.importarFuente(archivoDto, auth.getName());
    }

    @GetMapping("/solicitudes/pendientes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<SolicitudDTO> obtenerSolicitudesPendientes(@RequestParam Estado estado){
        return orquestadorService.obtenerSolicitudesPendientes(estado);
    }

    @PutMapping("/colecciones/hechos/modificacion")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void realizarCambioSolicitud(@RequestBody CambioDeHechoDTO cambio, Authentication auth){
        orquestadorService.realizarCambioSobreHecho(cambio, auth.getName());
    }

    @GetMapping("/hechos/dinamica")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<HechoDTO> obtenerHechosContribuyentes(){
        return orquestadorService.obtenerHechosContribuyentes();
    }

    /**
     * Endpoint del API Gateway para subir archivos multimedia al servicio dinámico.
     * @param files Lista de archivos multimedia.
     * @return Lista de URLs/Paths de los archivos subidos.
     */
    @PostMapping(value = "/multimediaProxy", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<String>> uploadFileProxy(@RequestParam("file") List<MultipartFile> files) {

        List<String> result = orquestadorService.subirArchivosMultimedia(files);
        return ResponseEntity.ok(result);
    }



}
