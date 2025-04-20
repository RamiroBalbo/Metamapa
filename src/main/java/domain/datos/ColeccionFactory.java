package domain.datos;

public class ColeccionFactory {
    public static Coleccion createColeccion(String nombre, String descripcion) {
        return new Coleccion(nombre, descripcion);
    }
}
