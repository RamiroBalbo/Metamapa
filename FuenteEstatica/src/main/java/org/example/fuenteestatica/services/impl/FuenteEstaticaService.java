package org.example.fuenteestatica.services.impl;

import lombok.extern.slf4j.Slf4j;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@Import(ModelMapperConfig.class)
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

        String fileDir = "/home/ramabalbo/UTN/DDSI/2025-tpa-mi-no-grupo-06/FuenteEstatica/src/main/resources/CSV";

        try {
            // Crear directorio si no existe
            Path dirPath = Paths.get(fileDir);
            Files.createDirectories(dirPath);

            // Nombre seguro del archivo
            String original = archivoMultipart.getOriginalFilename();
            String safeOriginal = (original != null) ? original.replaceAll("\\s+", "_") : "upload.csv";
            String safeName = UUID.randomUUID().toString() + "-" + safeOriginal;

            // Path final
            Path target = dirPath.resolve(safeName);

            // Guardar archivo subido
            archivoMultipart.transferTo(target.toFile());

            // Crear entidad
            FuenteEstatica fuente = new FuenteEstatica(target.toAbsolutePath().toString(), formato);

            // Validar extensión
            String extension = fuente.obtenerExtension();
            if (extension == null || !fuente.formatoDisponible(extension)) {
                throw new ValidationException("Formato no soportado: " + extension);
            }

            // Procesar e insertar en BD
            List<Hecho> hechos = fuente.importHechosFromFile();
            fuenteRepository.save(fuente);
            hechoRepository.saveAll(hechos);

            log.info("Se guardaron {} hechos en la BD", hechos.size());

        } catch (IOException e) {
            log.error("Error guardando archivo en {}", fileDir, e);
            throw new InternalServerException("No se pudo procesar el archivo subido");
        } catch (Exception e) {
            log.error("Error inesperado al crear fuente", e);
            throw new InternalServerException("Error inesperado al crear fuente");
        }
    }
}

