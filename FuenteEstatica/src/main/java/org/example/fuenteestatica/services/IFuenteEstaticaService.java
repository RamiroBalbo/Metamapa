package org.example.fuenteestatica.services;

import org.apache.coyote.BadRequestException;
import org.example.fuenteestatica.models.dtos.inputDTOs.FuenteInputDTO;
import org.example.fuenteestatica.models.dtos.outputDTOs.HechoOutputDTO;
import org.example.fuenteestatica.models.entities.FuenteEstatica;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IFuenteEstaticaService {
    void create(FuenteInputDTO inputDTO) throws BadRequestException;
}
