package org.example.fuentedinamica.models.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.enums.FormatosMultimedia;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.example.fuentedinamica.models.entities.enums.FormatosMultimedia.*;

@Setter
@Getter
@Entity
public class Multimedia {
    private static final Double TAMANIO_MAX_KB = 5000.0;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Transient
    private byte[] contenido;

    // aca se guarda el nombre del archivo que subio el contribuyente
    @Column(name = "nombre_archivo", nullable = false)
    private String nombreArchivo;

    // TODO: La idea es q el contenido se guarde en la nube
    @Column(name = "path_nube", nullable = false)
    private String multimediaPath = "../../resources/multimedia/";

    // aca se guarda la ruta absoluta del archivo: multimediaPath + nombreArchivo
    @Column(name = "path_absoluto", nullable = false)
    private String filePath;

    @Enumerated(EnumType.STRING)
    @Column(name = "formato")
    private FormatosMultimedia formato;

    private Map<String, FormatosMultimedia> valuesAsMap() {
        Map<String, FormatosMultimedia> map = new HashMap<>();
        map.put("JPEG", JPEG);
        map.put("jpg", JPG);
        map.put("mp4", MP4);
        return map;
    }

    public Double getTamanioKB() {
        return contenido != null ? contenido.length / 1024.0 : 0;
    }

    public Boolean tamanioMaxEnKB() {
        return this.getTamanioKB() <= TAMANIO_MAX_KB;
    }

    public Boolean formatoDisponible(String formato) {
        Map<String, FormatosMultimedia> formatosDisponibles = valuesAsMap();
        return formatosDisponibles.containsKey(formato);
    }

    public String obtenerFormato() {
        Pattern pattern = Pattern.compile("\\.([^.]+)$");
        Matcher matcher = pattern.matcher(this.nombreArchivo);

        if (matcher.find()) {
            return matcher.group(1).toLowerCase();
        }

        return null;
    }

}
