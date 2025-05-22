package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.dtos.inputDTOs.MultimediaInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;

public interface IMultimediaService {
    public MultimediaOutputDTO crear(MultimediaInputDTO dto) throws Exception;
}
