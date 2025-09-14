package com.example.proxymultimedia.services;

import org.springframework.web.multipart.MultipartFile;

public interface IMinioService {
    void subirArchivo(MultipartFile file, String objectName) throws Exception;
    void eliminarArchivo(String objectName) throws Exception;
}
