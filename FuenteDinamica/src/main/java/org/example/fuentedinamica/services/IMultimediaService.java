package org.example.fuentedinamica.services;

import org.example.fuentedinamica.models.dtos.inputDTOs.MultimediaInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;

public interface IMultimediaService {
    MultimediaOutputDTO create(MultimediaInputDTO dto) throws Exception;
}
