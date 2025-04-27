package domain.datos;

import domain.persona.Contribuyente;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Hecho {
    private Contribuyente contribuyente;
    private Origen origen;
    private List<String> etiquetas; // me parece que las etique
    private String titulo;
    private String descripcion;
    private String categoria;
    private Double lat;
    private Double lon;
    private LocalDate fecha;
    private LocalDate fechaDeCarga;
    private Estado estadoDenuncias = Estado.Rechazada;
    private List<CambioEstadoHecho> registroCambiosEstados;

    public Hecho(String titulo, String descripcion, String categoria, Double lat, Double lon, LocalDate fecha) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.lat = lat;
        this.lon = lon;
        this.fecha = fecha;
        this.etiquetas = new ArrayList<>();
        this.fechaDeCarga = LocalDate.now();
    }

    public void registrarCambioEstado(CambioEstadoHecho registroCambioEstado) {
        this.getRegistroCambiosEstados().add(registroCambioEstado);
    }


}
