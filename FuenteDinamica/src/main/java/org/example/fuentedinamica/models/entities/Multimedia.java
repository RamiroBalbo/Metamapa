package org.example.fuentedinamica.models.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
    private byte[] contenido;
    private String nombreArchivo;
    private FormatosMultimedia formato;
    private Long tamanioKB;

    private Map<String, FormatosMultimedia> valuesAsMap() {
        Map<String, FormatosMultimedia> map = new HashMap<>();
        map.put("JPEG", JPEG);
        map.put("jpg", JPG);
        map.put("mp4", MP4);
        return map;
    }

    public Long getTamanioKB() {
        return contenido != null ? contenido.length / 1024L : 0;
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
