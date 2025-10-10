package org.example.orquestador.controllers;

import org.example.orquestador.models.dto.ColeccionDTO;
import org.example.orquestador.models.dto.HechoDTO;
import org.example.orquestador.models.entities.TipoConsenso;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class OrquestadorController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    // el service que llama a los otros modulos

    //-----ACCESO PUBLICO-----

    @GetMapping("/coleccionesDisponibles")
    public List<ColeccionDTO> obtenerColeccionesDisponibles(){

    }

    @GetMapping("/colecciones/filtradas") // TODO: faltan los parametros
    public List<ColeccionDTO> obtenerColeccionesFiltradas(){}

    @GetMapping("/colecciones/{coleccionId}/navegacion")
    public List<HechoDTO> modoNavegacion(@PathVariable UUID coleccionId,@RequestParam TipoConsenso tipoConsenso){ // deberia ser a partir de una coleccion y devuelve hechos

    }

    //detalles de hechos ??

    //-------Acceso restringido a contribuyente y admn (creeria que admin si)-----

    @PostMapping("/hecho/nuevo")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE','ADMINISTRADOR') and hasPermission('SUBIR_HECHO')") // capaz no hace falta el permiso
    public HechoDTO subirHecho(){ // contribuyente registrado u anonimo y admin

    }

    @PostMapping("/hecho/editar")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE', 'ADMINISTRADOR') and hasPermission('EDITAR_HECHO')")
    public HechoDTO editarHecho(){ // SOlo contribuyente registrado y admin

    }

    @PostMapping("/hecho/solicitud")
    @PreAuthorize("hasAnyRole('CONTRIBUYENTE','ADMINISTRADOR') and hasPermission('SOLICITAR_ELIMINACION')")
    public void solicitudEliminacion(){ // devuelve la solicitud dto

    }


    //------Acceso restringido a admin----

    // TODO: Panel de control

    @DeleteMapping("/hecho/{idHecho}")
    @PreAuthorize("hasRole('ADMINISTRADOR') and hasPermission('ELIMINAR_HECHO')")
    public void eliminarHecho(@PathVariable UUID idHecho){}

    // mas...


}
