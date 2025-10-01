package org.example.fuenteestatica.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.example.fuenteestatica.models.dtos.inputDTOs.FuenteInputDTO;
import org.example.fuenteestatica.models.entities.enums.FormatoArchivo;
import org.example.fuenteestatica.services.IFuenteEstaticaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/fuenteEstatica")
@RequiredArgsConstructor
@Slf4j
public class FuenteEstaticaController {

    private final IFuenteEstaticaService fuenteService;


    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> createFuente(
            @RequestParam("archivo") MultipartFile archivo,
            @RequestParam("formato") FormatoArchivo formato
    ) {
        log.info("Recibida solicitud para crear fuente con archivo: {}", archivo.getOriginalFilename());

        FuenteInputDTO dto = new FuenteInputDTO();
        dto.setArchivo(archivo);
        dto.setFormato(formato);

        fuenteService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
