package org.example.fuentedinamica.services.impl;

import org.example.fuentedinamica.models.dtos.inputDTOs.MultimediaInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;
import org.example.fuentedinamica.models.entities.enums.FormatosMultimedia;
import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
import org.example.fuentedinamica.services.IMultimediaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

//TODO: Guardar unicamente lso path en la base de datos y escribir el contenido Multimedia en un directorio
@Service
public class MultimediaService implements IMultimediaService {
    @Autowired
    private IMultimediaRepository multimediaRepository;

    @Override
    public MultimediaOutputDTO create(MultimediaInputDTO dto) throws Exception {
        Multimedia multimedia = new Multimedia();

        multimedia.setTamanioKB(multimedia.getTamanioKB());
        if (!multimedia.tamanioMaxEnKB()) {
            throw new Exception("No se puede cargar el archivo, el tamaño maximo es de 5MB");
        }

        multimedia.setNombreArchivo(dto.getNombreArchivo());
        String formato = multimedia.obtenerFormato();
        if (formato == null || !multimedia.formatoDisponible(formato)) {
            throw new Exception("El formato del archivo no es valido");
        }
        FormatosMultimedia formatoMultimedia = FormatosMultimedia.valueOf(formato);
        multimedia.setFormato(formatoMultimedia);


        multimedia.setContenido(dto.getContenido());

        multimediaRepository.save(multimedia);

        return this.multimediaOutputDTO(multimedia);
    }

    private MultimediaOutputDTO multimediaOutputDTO(Multimedia multimedia) {
        MultimediaOutputDTO multimediaOutputDTO = new MultimediaOutputDTO();

        multimediaOutputDTO.setId(multimedia.getId());
        multimediaOutputDTO.setNombreArchivo(multimedia.getNombreArchivo());
        multimediaOutputDTO.setFormato(multimedia.getFormato());
        multimediaOutputDTO.setTamanio(multimedia.getTamanioKB());

        return multimediaOutputDTO;
    }
}
