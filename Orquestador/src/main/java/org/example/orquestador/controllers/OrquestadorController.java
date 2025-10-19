package org.example.orquestador.controllers;

import org.example.orquestador.models.dto.*;
import org.example.orquestador.models.entities.Estado;
import org.example.orquestador.models.entities.FormatoArchivo;
import org.example.orquestador.models.entities.TipoConsenso;
import org.example.orquestador.models.entities.consenso.AlgoritmoDeConsenso;
import org.example.orquestador.services.IOrquestadorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class OrquestadorController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private final IOrquestadorService orquestadorService;

    //TODO: Eze nombró la inyeccion del autenticador, ver si hace falta y para que ja

    public OrquestadorController(IOrquestadorService orquestadorService) {
        this.orquestadorService = orquestadorService;
    }

    //-----ACCESO PUBLICO-----

    @GetMapping("/colecciones")
    public ResponseEntity<PageResponseDTO<ColeccionDTO>> obtenerColeccionesDisponibles(@RequestParam(defaultValue = "0") int page,
                                                                                       @RequestParam(defaultValue = "10") int size){
        PageResponseDTO<ColeccionDTO> resultado = orquestadorService.obtenerColeccionesDisponibles(page,size);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("/colecciones/{coleccionId}")
    public ColeccionDTO obtenerColeccion(@PathVariable UUID coleccionId) {
        return orquestadorService.obtenerColeccion(coleccionId);
    }

    @GetMapping("/colecciones/filtradas/{coleccionId}")
    public ResponseEntity<PageResponseDTO<HechoDTO>> obtenerColeccionesFiltradas(
        @PathVariable UUID coleccionId,
        @RequestParam(required = false) String tipoDeNavegacion,
        @RequestParam(required = false) String origen,
        @RequestParam(required = false) String categoria,
        @RequestParam(required = false) String etiqueta,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fechaDeInicioDelAcontecimiento,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) ZonedDateTime fechaDeFinDelAcontecimiento,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size ) {

        PageResponseDTO<HechoDTO> hechos = orquestadorService.obtenerColeccionFiltrada(
            coleccionId, tipoDeNavegacion, origen, categoria, etiqueta, fechaDeInicioDelAcontecimiento, fechaDeFinDelAcontecimiento,page,size);
        return ResponseEntity.ok(hechos);
    }

    @GetMapping("/hechos/paginados")
    public ResponseEntity<PageResponseDTO<HechoDTO>> obtenerHechosPaginados(@RequestParam(defaultValue = "0") int page,
                                                                            @RequestParam(defaultValue = "10") int size){
        PageResponseDTO<HechoDTO> resultado = orquestadorService.obtenerHechosPaginados(page,size);
        return ResponseEntity.ok(resultado);
    }


    @GetMapping("/colecciones/{coleccionId}/navegacion")
    public List<HechoDTO> modoNavegacion(@PathVariable UUID coleccionId,@RequestParam TipoConsenso tipoConsenso){ // deberia ser a partir de una coleccion y devuelve hechos
        return orquestadorService.modoNavegacion(coleccionId,tipoConsenso);
    }


    @GetMapping("/hechos/{hechoId}")
    public HechoDTO obtenerHecho(@PathVariable UUID hechoId){
        return orquestadorService.obtenerHecho(hechoId);
    }

    @GetMapping(value = "/hechosMapa", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<PageResponseDTO<HechoMapaDTO>> obtenerHechosMapaPaginados(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponseDTO<HechoMapaDTO> resultado = orquestadorService.obtenerHechosMapa(page, size);
        return ResponseEntity.ok(resultado);
    }

    @GetMapping("colecciones/destacadas")
    public List<ColeccionDTO> obtenerDestacadas(){
        return orquestadorService.getColeccionesDestacadas();
    }


    @PostMapping("/hechos/solicitud/{hechoId}")
    public SolicitudtDTO solicitudEliminacion(@PathVariable UUID hechoId,SolicitudtDTO solicitud){ // TODO: Hacer input output en todo
        return orquestadorService.solicitarEliminacion(hechoId,solicitud);
    }

    @GetMapping("/categorias")
    public List<CategoriaDTO> obtenerCategorias(){
        return orquestadorService.getAllCategorias();
    }

    @GetMapping("/categoria/{id}")
    public CategoriaDTO obtenerCategoria(@PathVariable UUID categoriaId){
        return orquestadorService.obtenerCategoria(categoriaId);
    }

    //-------Acceso restringido a contribuyente y admn (creeria que admin si)-----

    @PostMapping("/hechos")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE_REGISTRADO','CONTRIBUYENTE_ANONIMO','ADMINISTRADOR') and hasPermission('SUBIR_HECHO')")
    public HechoDTO subirHecho(@RequestParam HechoDTO hechoDTO, Authentication auth){
        String username = auth.getName();
        return orquestadorService.subirHecho(username,hechoDTO);
    } // TODO: poner el autenticador para recuperar datos del usuario

    @PutMapping("/hechos/{hechoId}")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE_REGISTRADO','CONTRIBUYENTE_ANONIMO','ADMINISTRADOR') and hasPermission('EDITAR_HECHO')")
    public HechoDTO editarHecho(@PathVariable UUID hechoId, @RequestParam HechoDTO hechoDTO){
        return orquestadorService.editarHecho(hechoId,hechoDTO);
    }

    @GetMapping("/hechos/misHechos")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE_REGISTRADO','CONTRIBUYENTE_ANONIMO','ADMINISTRADOR')")
    public List<HechoDTO> getMisHechos(@RequestParam Authentication auth){
        String nombre = auth.getName();
        return orquestadorService.getMisHechos(nombre);
    }

    //------Acceso restringido a admin----
    @DeleteMapping("/hechos/{hechoId}")
    public void deleteHecho(@PathVariable UUID hechoId) {orquestadorService.eliminarHecho(hechoId);}

    @PostMapping("/colecciones")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasPermission('SUBIR_COLECCION')") // capaz no hace falta el permiso
    public ColeccionDTO subirColeccion(ColeccionDTO coleccionDTO){
        return orquestadorService.subirColeccion(coleccionDTO);
    }

    @PostMapping("/colecciones/{coleccionId}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasPermission('EDITAR_COLECCION')")
    public ColeccionDTO editarColeccion(@PathVariable UUID coleccionId,@RequestParam UUID personaId,@RequestParam ColeccionDTO coleccionDTO){
        return orquestadorService.editarColeccion(coleccionId,personaId,coleccionDTO);
    } //TODO: Ver lo de persona id

    @DeleteMapping("/colecciones/{coleccionId}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasPermission('ELIMINAR_HECHO')")
    public void eliminarColeccion(@PathVariable UUID coleccionId){
        orquestadorService.eliminarColeccion(coleccionId);
    }

    @PostMapping("/colecciones/solicitudes")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasPermission('CAMBIAR_SOLICITUD')")
    public void realizarCambioSolicitud(@RequestBody CambioDeEstadoDTO cambio){
        orquestadorService.realizarCambioSobreEstado(cambio);
    }

    @PutMapping("/{coleccionId}/algoritmo")
    public ColeccionDTO configurarAlgoritmo(
            @PathVariable UUID coleccionId,
            @RequestParam AlgoritmoDeConsenso tipoAlgoritmo
    ) {
        return orquestadorService.configurarAlgoritmo(coleccionId,tipoAlgoritmo);
    }

    @PutMapping("/fuente")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasPermission('IMPORTAR_ARCHIVO')")
    public void importarFuente(@RequestBody ArchivoDTO archivoDto) throws IOException { // TODO: Rev, lo puse por intellij, ni idea
        orquestadorService.importarFuente(archivoDto);
    }

    @GetMapping("/solicitudes/pendientes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<SolicitudtDTO> obtenerSolicitudesPendientes(@RequestParam Estado estado){
        return orquestadorService.obtenerSolicitudesPendientes(estado);
    }

    @PutMapping("/colecciones/hechos/modificacion")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasPermission('CAMBIAR_HECHO')")
    public void realizarCambioSolicitud(@RequestBody CambioDeHechoDTO cambio){
        orquestadorService.realizarCambioSobreHecho(cambio);
    }

    @GetMapping("/hechosContribuyentes")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<HechoDTO> obtenerHechosContribuyentes(){
        return orquestadorService.obtenerHechosContribuyentes();
    }


}
