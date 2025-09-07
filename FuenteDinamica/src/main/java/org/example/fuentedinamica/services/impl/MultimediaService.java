package org.example.fuentedinamica.services.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.example.fuentedinamica.models.dtos.inputDTOs.MultimediaInputDTO;
import org.example.fuentedinamica.models.dtos.outputDTOs.MultimediaOutputDTO;
import org.example.fuentedinamica.models.entities.enums.FormatosMultimedia;
import org.example.fuentedinamica.models.entities.Multimedia;
import org.example.fuentedinamica.models.repositories.IMultimediaRepository;
import org.example.fuentedinamica.services.IMultimediaService;
import org.example.utils.ErrorHandler.gloabalExceptions.ConflictException;
import org.example.utils.ErrorHandler.gloabalExceptions.InternalServerException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Import(ModelMapperConfig.class)

@Slf4j
//TODO: Guardar unicamente lso path en la base de datos y escribir el contenido Multimedia en un directorio
@Service
public class MultimediaService implements IMultimediaService {
    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private IMultimediaRepository multimediaRepository;

    @Override
    public MultimediaOutputDTO create(MultimediaInputDTO dto) throws Exception {
        Multimedia multimedia = new Multimedia();

        if (!multimedia.tamanioMaxEnKB()) {
            throw new BadRequestException("No se puede cargar el archivo, el tamaño maximo es de 5MB");
        }

        multimedia.setNombreArchivo(dto.getNombreArchivo());
        String formato = multimedia.obtenerFormato();
        if (formato == null || !multimedia.formatoDisponible(formato)) {
            throw new BadRequestException("El formato del archivo no es válido. Formato: " + formato);
        }
        FormatosMultimedia formatoMultimedia = FormatosMultimedia.valueOf(formato);
        multimedia.setFormato(formatoMultimedia);

        multimedia.setFormato(FormatosMultimedia.valueOf(formato));
        multimedia.setFilePath(multimedia.getMultimediaPath() + dto.getNombreArchivo());

        Multimedia multimediasaved = multimediaRepository.save(multimedia);

        guardarEnDisco(multimedia);

        return modelMapper.map(multimediasaved, MultimediaOutputDTO.class);
    }

    // Cargar todos los hilos genrados por este metodo a las 4 am.
    // @Scheduled(cron = "0 0 4 * * *")
    @Async
    protected void guardarEnDisco(Multimedia multimedia) {
        if (multimedia.getContenido() == null) {
            log.error("No se puede guardar el archivo multimedia, el contenido es nulo");
            return;
        }

        Path path = Path.of(multimedia.getFilePath());
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, multimedia.getContenido());
            log.info("Archivo guardado en: {}", path);
        } catch (IOException e) {
            log.error("Error al guardar archivo multimedia: {}", e.getMessage());
            throw new InternalServerException("No se pudo guardar el archivo multimedia");
            // es un error 500
        }
    }
}
