package org.example.agregador.models.entities.ubicacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "Ubicaciones")
@AllArgsConstructor
@NoArgsConstructor
public class Ubicacion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "Latitud")
    private Double latitud;

    @Column(name = "Longitud")
    private Double longitud;

    @Column(name = "Calle")
    private String calle;

    @Column(name = "Altura")
    private Integer altura;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "provincia_id")
    private Provincia provincia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "municipio_id")
    private Municipio municipio;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ciudad_id")
    private Ciudad ciudad;

    String getNombreCompleto(){
        String nombreCompleto = "";

        if(provincia != null){
            nombreCompleto += provincia.getNombre();
        }
        if(municipio != null){
            nombreCompleto += ", " + municipio.getNombre();
        }
        if(ciudad != null){
            nombreCompleto += ", " + ciudad.getNombre();
        }
        if(calle != null){
            nombreCompleto += ", " + calle;
        }
        if(altura != null){
            nombreCompleto += "- " + altura;
        }

        return nombreCompleto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Ubicacion ubicacion = (Ubicacion) o;
        // Compara lo que consideres que hace única a una ubicación
        // Usualmente latitud y longitud es suficiente, o provincia/municipio/ciudad
        return Objects.equals(latitud, ubicacion.latitud) &&
                Objects.equals(longitud, ubicacion.longitud) &&
                Objects.equals(calle, ubicacion.calle) &&
                Objects.equals(altura, ubicacion.altura);
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitud, longitud, calle, altura);
    }
}
