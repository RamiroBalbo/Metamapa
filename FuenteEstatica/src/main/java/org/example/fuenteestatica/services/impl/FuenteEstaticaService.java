package org.example.fuenteestatica.services.impl;

import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.example.fuenteestatica.models.dtos.inputDTOs.FuenteInputDTO;
import org.example.fuenteestatica.models.entities.FuenteEstatica;
import org.example.fuenteestatica.models.entities.Hecho;
import org.example.fuenteestatica.models.entities.enums.FormatoArchivo;
import org.example.fuenteestatica.models.repositories.IFuenteRepository;
import org.example.fuenteestatica.models.repositories.IHechoRepository;
import org.example.fuenteestatica.services.IFuenteEstaticaService;
import org.example.utils.ErrorHandler.gloabalExceptions.InternalServerException;
import org.example.utils.ErrorHandler.gloabalExceptions.ValidationException;
import org.example.utils.MapperDTO.ModelMapperConfig;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Import(ModelMapperConfig.class)

@Slf4j
@Service
public class FuenteEstaticaService implements IFuenteEstaticaService {
    @Autowired
    private ModelMapper mapperDTO;
    @Autowired
    private IFuenteRepository fuenteRepository;
    @Autowired
    private IHechoRepository hechoRepository;

    @Override
    @Transactional
    public void create(FuenteInputDTO inputDTO) {
        MultipartFile archivoMultipart = inputDTO.getArchivo();
        FormatoArchivo formato = inputDTO.getFormato();

        File archivo;
        try {
            archivo = File.createTempFile("upload-", archivoMultipart.getOriginalFilename());
            archivoMultipart.transferTo(archivo);
        } catch (IOException e) {
            log.error("Error creando archivo temporal", e);
            throw new InternalServerException("No se pudo procesar el archivo subido");
        }

        FuenteEstatica fuente = new FuenteEstatica(
                archivo.getAbsolutePath(),
                formato
        );

        String extension = fuente.obtenerExtension();
        if (extension == null || !fuente.formatoDisponible(extension)) {
            throw new ValidationException("Formato no soportado: " + extension);
        }

        try {
            List<Hecho> hechos = fuente.importHechosFromFile();
            fuenteRepository.save(fuente);
            hechoRepository.saveAll(hechos);
            log.info("Se guardaron {} hechos en la BD", hechos.size());
        } catch (IOException e) {
            log.error("Error al importar hechos del archivo", e);
            throw new InternalServerException("Error al importar hechos del archivo");
        } catch (Exception e) {
            log.error("Error inesperado al crear fuente", e);
            throw new InternalServerException("Error inesperado al crear fuente");
        }
    }

}

