package org.example.fuenteestatica.models.entities;

import static org.example.fuenteestatica.models.entities.enums.FormatoArchivo.*;
import org.example.fuenteestatica.models.entities.enums.FormatoArchivo;
import org.example.utils.MapperDAO.MapperDAO;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FuenteEstatica {
    private UUID id;
    private String path;
    private Persona administrador;
    private FormatoArchivo formato;

    private Map<String, FormatoArchivo> valuesAsMap() {
        Map<String, FormatoArchivo> map = new HashMap<>();
        map.put("CSV",CSV);
        map.put("XML",XML);
        return map;
    }

    public List<Hecho> importHechosFromFile() throws IOException {
        return MapperDAO.map(this.path, Hecho.class);
    }


    private Boolean formatoDisponible(String formato) {
        Map<String, FormatoArchivo> formatosDisponibles = valuesAsMap();
        return formatosDisponibles.containsKey(formato);
    }

    private String obtenerExtension() {
        Pattern pattern = Pattern.compile("\\.([^.]+)$");
        Matcher matcher = pattern.matcher(this.path);
        if (matcher.find()) {
            return matcher.group(1).toLowerCase();
        }
        return null;
    }

    private void validarFormato(String path){
        String extension = obtenerExtension();
        if (extension == null || !formatoDisponible(extension)){
            throw new IllegalArgumentException("Formato no soportado: " + extension);
        }
    }

    public FuenteEstatica(String path, Persona administrador, FormatoArchivo formato) {
        this.path = path;
        this.administrador = administrador;
        this.formato = formato;

        validarFormato(path);
    }

    //TODO: Quizas implementar un metodo el cual valide el tamanio de la imagen, fijarse tambien en FuenteDinamica -> Multimedia

}
