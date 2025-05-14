package domain.persona;

import domain.fuente.Importador;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Administrador {
    public String nombre;
    public String apellido;
    public Importador importador;

    public Administrador(String nombre, String apellido) {
        this.nombre = nombre;
        this.apellido = apellido;
    }
}