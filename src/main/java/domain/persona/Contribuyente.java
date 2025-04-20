package domain.persona;

import domain.Fuente.Fuente;
import domain.Fuente.FuenteContribuyente;
import domain.datos.Hecho;
import domain.datos.Origen;
import domain.datos.Solicitud;
import domain.datos.Estado;
import lombok.Getter;

import java.time.LocalDate;
import java.time.Period;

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

    private Boolean esMayorEdad(Boolean confirmar) {
        return confirmar;
    }

    //TODO: Faltan los atributos categoria, code smell muchos atributos
    public void aportarHecho(Boolean esMayorEdad, String titulo,
                             String descripcion, LocalDate fecha, Float lat, Float lon, Origen origen) {

        if (!esMayorEdad) { throw new RuntimeException("Tenés que ser mayor de edad para aportar un hecho"); }

        Hecho hecho = new Hecho(this, titulo,
                descripcion, lat, lon, fecha, origen);

        FuenteContribuyente fuente = new FuenteContribuyente();

        fuente.agregarHecho(hecho);
    }

    public void denunciarHecho(String descripcion, Hecho hecho) {
        Solicitud denuncia = new Solicitud(hecho,descripcion, Estado.Pendiente);
    }
}