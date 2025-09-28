package com.example.multimediaproxy.services;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface IMultimediaService {
    List<String> create(List<MultipartFile> files);
    void delete(List<String> paths);
}
