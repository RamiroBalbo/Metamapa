package org.example.agregador.models.entities.filtro;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import org.example.agregador.models.entities.Hecho;

@Getter
@Entity
@DiscriminatorValue("FILTRO_POR_UBICACION")
public class FiltroPorUbicacion extends Filtro {
    @Column(name = "provincia")
    private String provincia;
    @Column(name = "municipio")
    private String municipio;
    @Column(name = "ciudad")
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
        if (hecho.getUbicacion() == null) {
            return false;
        }

        boolean coincideProvincia = true;
        if (this.provincia != null) {
            coincideProvincia = hecho.getUbicacion().getProvincia() != null &&
                    this.provincia.equalsIgnoreCase(hecho.getUbicacion().getProvincia().getNombre());
        }

        boolean coincideMunicipio = true;
        if (this.municipio != null) {
            coincideMunicipio = hecho.getUbicacion().getMunicipio() != null &&
                    this.municipio.equalsIgnoreCase(hecho.getUbicacion().getMunicipio().getNombre());
        }

        boolean coincideCiudad = true;
        if (this.ciudad != null) {
            coincideCiudad = hecho.getUbicacion().getCiudad() != null &&
                    this.ciudad.equalsIgnoreCase(hecho.getUbicacion().getCiudad().getNombre());
        }

        return coincideProvincia && coincideMunicipio && coincideCiudad;
    }

}
