package domain.persona;

import domain.datos.Hecho;
import domain.datos.Origen;
import domain.datos.Solicitud;
import domain.datos.Ubicacion;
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
    public void aportarHecho(Boolean esMayorEdad, Contribuyente contribuyente, String titulo,
                             String descripcion, LocalDate fecha, Ubicacion ubicacion, Origen origen) {

        //esMayorEdad(input);

        if (esMayorEdad) {
            Hecho hecho = new Hecho(contribuyente, titulo,
                                descripcion, ubicacion, fecha, origen);
        }
    }

    public void denunciarHecho(String descripcion, Hecho hecho) {
        Solicitud denuncia = new Solicitud(hecho,descripcion, Estado.Pendiente);
    }
}