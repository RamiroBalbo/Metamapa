package org.example.fuenteestatica.models.entities;

import static org.example.fuenteestatica.models.entities.enums.FormatoArchivo.*;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.example.fuenteestatica.models.entities.enums.FormatoArchivo;
import org.example.utils.MapperDAO.MapperDAO;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name= "Fuente estatica")
public class FuenteEstatica {
    @Id
    @GeneratedValue(strategy= GenerationType.AUTO)
    private UUID id;

    @Column(name= "Path")
    private String path;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name="Administrador")
    private Persona administrador;

    @Column(name="Formato")
    @Enumerated(EnumType.STRING)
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


    public Boolean formatoDisponible(String formato) {
        Map<String, FormatoArchivo> formatosDisponibles = valuesAsMap();
        return formatosDisponibles.containsKey(formato);
    }

    public String obtenerExtension() {
        Pattern pattern = Pattern.compile("\\.([^.]+)$");
        Matcher matcher = pattern.matcher(this.path);
        if (matcher.find()) {
            return matcher.group(1).toLowerCase();
        }
        return null;
    }

    public FuenteEstatica(String path, Persona administrador, FormatoArchivo formato) {
        this.path = path;
        this.administrador = administrador;
        this.formato = formato;
    }

    //TODO: Quizas implementar un metodo el cual valide el tamanio de la imagen, fijarse tambien en FuenteDinamica -> Multimedia

}
