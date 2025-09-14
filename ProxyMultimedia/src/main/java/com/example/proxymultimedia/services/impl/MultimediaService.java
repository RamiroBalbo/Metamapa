package com.example.proxymultimedia.services.impl;

import com.example.proxymultimedia.conf.ConfigProperties;
import com.example.proxymultimedia.conf.MinioProperties;
import com.example.proxymultimedia.models.domain.FormatosMultimedia;
import com.example.proxymultimedia.models.domain.Multimedia;
import com.example.proxymultimedia.models.repositories.IMultimediaRepository;
import com.example.proxymultimedia.services.IMinioService;
import com.example.proxymultimedia.services.IMultimediaService;
import org.example.utils.ErrorHandler.gloabalExceptions.ValidationException;
import org.example.utils.MapperDTO.ModelMapperConfig;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
    public List<String> create(List<MultipartFile> files) {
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
            UUID uuid = UUID.randomUUID();
            multimedia.setId(uuid);

            String nombreDelArchivo = uuid + "." + formato.name().toLowerCase();
            multimedia.setFormato(formato);
            multimedia.setTamanioEnBytes(tamanioEnBytes);
            multimedia.setNombreDelArchivo(nombreDelArchivo);

            multimediaRepository.save(multimedia);

            try {
                minioService.subirArchivo(file, nombreDelArchivo);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            // Construimos la URL pública del proxy
            String path = configMinio.getUrl() + "/" + configMinio.getBucketName() + nombreDelArchivo;
            multimedia.setMultimediaPath(path);

            paths.add(path);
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
        return configProperties.getMaxImageSize() >= tamanio;
    }

    private Boolean tamanioValidoVideo(Long tamanio) {
        return  configProperties.getMaxImageSize() >= tamanio;
    }

}
