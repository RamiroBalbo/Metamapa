package domain.persona;

import domain.fuente.FuenteContribuyente;
import domain.datos.Hecho;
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

    public Solicitud denunciarHecho(String descripcion, Hecho hecho) {
        Solicitud denuncia = new Solicitud(hecho,descripcion, Estado.Pendiente,this);
        hecho.setEstadoDenuncias(Estado.Pendiente);
        return denuncia;
    }
}