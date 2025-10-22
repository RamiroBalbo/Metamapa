package com.example.multimediaproxy.services.impl;

import com.example.multimediaproxy.conf.ConfigProperties;
import com.example.multimediaproxy.conf.MinioProperties;
import com.example.multimediaproxy.models.domain.FormatosMultimedia;
import com.example.multimediaproxy.models.domain.Multimedia;
import com.example.multimediaproxy.models.repositories.IMultimediaRepository;
import com.example.multimediaproxy.services.IMinioService;
import com.example.multimediaproxy.services.IMultimediaService;
import org.example.utils.ErrorHandler.gloabalExceptions.ValidationException;
import org.example.utils.MapperDTO.ModelMapperConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;



@Service
public class MultimediaService implements IMultimediaService {

    @Autowired
    private IMultimediaRepository multimediaRepository;

    @Autowired
    private IMinioService minioService;

    @Autowired
    private ConfigProperties configProperties;

    @Autowired
    private MinioProperties configMinio;

    @Override
    @Transactional // Asegúrate de que este método sea transaccional
    public List<String> create(List<MultipartFile> files) {
        List<Multimedia> nuevasMultimedia = new ArrayList<>();
        List<String> paths = new ArrayList<>();

        for (MultipartFile file : files) {
            FormatosMultimedia formato = Multimedia.formatosPermitidos(file.getContentType());
            if (formato == null)
                throw new ValidationException("El formato del archivo no está permitido: " + file.getOriginalFilename());

            Long tamanioEnBytes = file.getSize();
            if (file.getContentType().startsWith("image/") && !tamanioValidoImagen(tamanioEnBytes)) {
                throw new ValidationException("La imagen excede el tamaño máximo permitido: " + file.getOriginalFilename());
            } else if (file.getContentType().startsWith("video/") && !tamanioValidoVideo(tamanioEnBytes)) {
                throw new ValidationException("El video excede el tamaño máximo permitido: " + file.getOriginalFilename());
            }

            Multimedia multimedia = new Multimedia();

            UUID uuid = UUID.randomUUID(); // Usar solo para el nombre del archivo
            String nombreDelArchivo = uuid + "." + formato.name().toLowerCase();

            multimedia.setFormato(formato);
            multimedia.setTamanioEnBytes(tamanioEnBytes);
            multimedia.setNombreDelArchivo(nombreDelArchivo);

            // 2. Subir el archivo a MinIO (antes de persistir)
            try {
                minioService.subirArchivo(file, nombreDelArchivo);
            } catch (Exception e) {
                throw new RuntimeException("Error al subir archivo a MinIO", e);
            }

            // 3. Asignar el path final
            String path = configMinio.getUrl() + "/" + configMinio.getBucketName() + "/" + nombreDelArchivo;
            multimedia.setMultimediaPath(path);

            // 4. Agregar a la lista
            nuevasMultimedia.add(multimedia);
            paths.add(path);
        }

        // 5. GUARDAR TODAS EN UNA OPERACIÓN ATÓMICA
        if (!nuevasMultimedia.isEmpty()) {
            multimediaRepository.saveAllAndFlush(nuevasMultimedia);
        }

        return paths;
    }


    @Override
    public void delete(List<String> paths) {
        for (String path : paths) {
            Multimedia multimedia = multimediaRepository.findByMultimediaPath(path);

            try {
                minioService.eliminarArchivo(multimedia.getNombreDelArchivo());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            multimediaRepository.delete(multimedia);
        }
    }



    private Boolean tamanioValidoImagen(Long tamanio) {
        return configProperties.getMaxImageSizeBytes() >= tamanio;
    }

    private Boolean tamanioValidoVideo(Long tamanio) {
        return  configProperties.getMaxImageSizeBytes() >= tamanio;
    }

}
