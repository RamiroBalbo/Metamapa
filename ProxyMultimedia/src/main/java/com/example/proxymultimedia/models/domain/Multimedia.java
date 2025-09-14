package com.example.proxymultimedia.models.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

import static com.example.proxymultimedia.models.domain.FormatosMultimedia.*;


@Setter
@Getter
@Entity
public class Multimedia {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "nombre_archivo", nullable = false)
    private String nombreDelArchivo;

    @Enumerated(EnumType.STRING)
    private FormatosMultimedia formato;

    @Column(name = "tamanio", nullable = false)
    private Long tamanioEnBytes;

    @Column(name = "multimedia_path", nullable = false)
    private String multimediaPath;

    public static FormatosMultimedia formatosPermitidos(String contentType) {
        if (contentType == null) return null;

        return switch (contentType.toLowerCase()) {
            case "image/png" -> FormatosMultimedia.PNG;
            case "image/jpg" -> JPG;
            case "image/jpeg" -> JPEG;
            case "video/mp4" -> MP4;
            default -> null;
        };
    }
}

