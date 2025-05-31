package org.example.fuentedinamica.models.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
//TODO: Deberian guardarse en una nube y pasar la ruta en el OutputDTO
public class Multimedia {
    //TODO: Moverlo a un config.properties
    private static final Long TAMANIO_MAX_KB = 5000L;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotBlank
    private byte[] contenido;

    @NotBlank
    private String nombreArchivo;

    @NotBlank
    private FormatosMultimedia formato;

    @NotBlank
    @Max(5000L)
    private Double tamanioKB;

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
        return this.tamanioKB <= TAMANIO_MAX_KB;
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
