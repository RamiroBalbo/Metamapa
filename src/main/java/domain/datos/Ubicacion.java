package domain.datos;

public class Ubicacion {
    private float latitud;
    private float longitud;

    // private String referencia;
    public float getLatitud() {
        return latitud;
    }

    public float getLongitud() {
        return longitud;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false; // verifica q sea misma clase
        Ubicacion that = (Ubicacion) o;
        return Float.compare(that.latitud, latitud) == 0 &&
                Float.compare(that.longitud, longitud) == 0;
    }

}
