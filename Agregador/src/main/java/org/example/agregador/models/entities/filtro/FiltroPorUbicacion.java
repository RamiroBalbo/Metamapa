package org.example.agregador.models.entities.filtro;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import org.example.agregador.models.entities.Hecho;

@Getter
@Entity
@DiscriminatorValue("UBICACION")
public class FiltroPorUbicacion extends Filtro {
    private String provincia;
    private String municipio;
    private String ciudad;

    public FiltroPorUbicacion(String provincia, String municipio, String ciudad) {
        super(TipoFiltro.FILTRO_POR_UBICACION);
        this.provincia = provincia;
        this.municipio = municipio;
        this.ciudad = ciudad;
    }

    public FiltroPorUbicacion() {

    }

    @Override
    protected Boolean condicion(Hecho hecho) {
        return (provincia == null || provincia.equalsIgnoreCase(hecho.getUbicacion().getProvincia().getNombre()))
                && (municipio == null || municipio.equalsIgnoreCase(hecho.getUbicacion().getMunicipio().getNombre()))
                && (ciudad == null || ciudad.equalsIgnoreCase(hecho.getUbicacion().getCiudad().getNombre()));
    }

}
