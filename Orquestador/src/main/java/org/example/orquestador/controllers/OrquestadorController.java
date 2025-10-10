package org.example.orquestador.controllers;

import jakarta.websocket.server.PathParam;
import org.example.orquestador.models.dto.ColeccionDTO;
import org.example.orquestador.models.dto.HechoDTO;
import org.example.orquestador.models.dto.SolicitudtDTO;
import org.example.orquestador.models.entities.TipoConsenso;
import org.example.orquestador.services.IOrquestadorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class OrquestadorController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    @Autowired
    private final IOrquestadorService orquestadorService;

    public OrquestadorController(IOrquestadorService orquestadorService) {
        this.orquestadorService = orquestadorService;
    }

    //-----ACCESO PUBLICO-----

    @GetMapping("/coleccionesDisponibles")
    public List<ColeccionDTO> obtenerColeccionesDisponibles(){
        return orquestadorService.obtenerColeccionesDisponibles();
    }

    @GetMapping("/colecciones/filtradas") // TODO: faltan los parametros
    public List<ColeccionDTO> obtenerColeccionesFiltradas(){
        return orquestadorService.obtenerColeccionesFiltradas();
    }

    @GetMapping("/colecciones/{coleccionId}/navegacion")
    public List<HechoDTO> modoNavegacion(@PathVariable UUID coleccionId,@RequestParam TipoConsenso tipoConsenso){ // deberia ser a partir de una coleccion y devuelve hechos
        return orquestadorService.modoNavegacion(coleccionId,tipoConsenso);
    }

    //detalles de hechos ??

    //-------Acceso restringido a contribuyente y admn (creeria que admin si)-----

    @PostMapping("/hecho/nuevo")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE','ADMINISTRADOR') and hasPermission('SUBIR_HECHO')") // capaz no hace falta el permiso
    public HechoDTO subirHecho(HechoDTO hechoDTO){ // contribuyente registrado u anonimo y admin
        return orquestadorService.subirHecho(hechoDTO);
    }

    @PostMapping("/hecho/editar/{hechoId}")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE', 'ADMINISTRADOR') and hasPermission('EDITAR_HECHO')")
    public HechoDTO editarHecho(@PathVariable UUID hechoId,@RequestParam UUID personaId,@RequestParam HechoDTO hechoDTO){ // SOlo contribuyente registrado y admin
        return orquestadorService.editarHecho(hechoId,personaId,hechoDTO);
    }

    @PostMapping("/hecho/solicitud/{hechoId}")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE','ADMINISTRADOR') and hasPermission('SOLICITAR_ELIMINACION')")
    public SolicitudtDTO solicitudEliminacion(@PathVariable UUID hechoId,SolicitudtDTO solicitud){ // TODO: Hacer input output en todo
        return orquestadorService.solicitarEliminacion(hechoId,solicitud);
    }


    //------Acceso restringido a admin----

    // TODO: Panel de control

    @DeleteMapping("/hecho/{idHecho}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasPermission('ELIMINAR_HECHO')")
    public void eliminarHecho(@PathVariable UUID idHecho){
        orquestadorService.eliminarHecho(idHecho);
    }

    // mas...


}
