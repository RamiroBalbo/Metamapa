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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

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

    private static final Logger logger = LoggerFactory.getLogger(FuenteEstaticaService.class);

    @Value("${app.upload.base-dir}")
    private String uploadBaseDir;

    @Override
    @Transactional
    public void create(FuenteInputDTO inputDTO) {
        logger.info("Solicitud para crear nueva fuente estatica");
        long starTime= System.currentTimeMillis();
        MultipartFile archivoMultipart = inputDTO.getArchivo();
        FormatoArchivo formato = inputDTO.getFormato();

        String subCarpeta = formato.name();

        Path fileDir = Paths.get(uploadBaseDir, subCarpeta);

        try {
            if (Files.notExists(fileDir)) {
                Files.createDirectories(fileDir);
            }

            String original = archivoMultipart.getOriginalFilename();
            String safeName = (original != null) ? original.replaceAll("\\s+", "_") : "upload_temp";

            Path target = fileDir.resolve(safeName).toAbsolutePath().normalize();

            logger.info("Recibida solicitud para crear fuente con archivo: {} en {}", original, target.toString());

            archivoMultipart.transferTo(target.toFile());

            FuenteEstatica fuente = new FuenteEstatica(target.toString(), formato);

            String extension = fuente.obtenerExtension();
            if (extension == null || !fuente.formatoDisponible(extension)) {
                Files.deleteIfExists(target);
                logger.error("Formato no soportado. Formato: {}",extension);
                throw new ValidationException("Formato no soportado: " + extension);
            }

            List<Hecho> hechos = fuente.importHechosFromFile();
            hechos.forEach(h -> h.setConsultado(false));
            fuenteRepository.save(fuente);
            hechoRepository.saveAll(hechos);

            long endTime = System.currentTimeMillis()-starTime;
            log.info("Se guardaron {} hechos en la BD. Tiempo: {} ms", hechos.size(), endTime);

        } catch (IOException e) {
            log.error("Error guardando archivo en {}", fileDir.toAbsolutePath().toString(), e);
            throw new InternalServerException("No se pudo procesar el archivo subido");
        } catch (Exception e) {
            log.error("Error inesperado al crear fuente", e);
            throw new InternalServerException("Error inesperado al crear fuente");
        }
    }
}