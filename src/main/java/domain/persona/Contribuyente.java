package domain.persona;

import domain.Fuente.Fuente;
import domain.Fuente.FuenteContribuyente;
import domain.Fuente.Importador;
import domain.datos.Hecho;
import domain.datos.Origen;
import domain.datos.Solicitud;
import domain.datos.Estado;
import lombok.Getter;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Getter
public class Contribuyente {
    private String nombre;
    private String apellido;
    private LocalDate fechaNacimiento;

    public Contribuyente() {
    }

    public Contribuyente(String nombre, String ... args) {
        this.nombre = nombre;
        this.apellido = args[0];
        this.fechaNacimiento = LocalDate.ofEpochDay(Integer.parseInt(args[1]));
    }

    public Integer edad() {
        return Period.between(this.fechaNacimiento, LocalDate.now()).getYears();
    }

    private Hecho crearHecho(String titulo, String descripcion, LocalDate fecha, Float lat, Float lon) {

        return new Hecho(this, titulo, descripcion, lat, lon, fecha);
    }

    private void aportarHecho(Boolean esMayorEdad, Hecho hecho) {

        if (!esMayorEdad) { throw new RuntimeException("Tenés que ser mayor de edad para aportar un hecho"); }

        FuenteContribuyente fuente = new FuenteContribuyente();

        fuente.agregar(hecho);
    }

    private void aportarHechos(Boolean esMayorEdad, List<Hecho> hechos) {
        hechos.forEach(
                hecho -> aportarHecho(esMayorEdad, hecho)
        );
    }

    private void denunciarHecho(String descripcion, Hecho hecho) {
        Solicitud denuncia = new Solicitud(hecho,descripcion, Estado.Pendiente);
    }
}