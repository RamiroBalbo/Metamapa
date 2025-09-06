package org.example.fuentedinamica.models.entities.ubicacion;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.agregador.models.entities.ubicacion.Municipio;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "Ubicaciones")
@AllArgsConstructor
@NoArgsConstructor
public class Ubicacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "UUID")
    private UUID id;

    @Column(name = "Latitud", nullable = true)
    private Double latitud;

    @Column(name = "Longitud", nullable = true)
    private Double longitud;

    @Column(name = "Calle", nullable = true)
    private String calle;

    @Column(name = "Altura", nullable = true)
    private Integer altura;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "provincia_id", nullable = false)
    private Provincia provincia;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "municipio_id", nullable = true)
    private Municipio municipio;


    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ciudad_id", nullable = true)
    private Ciudad ciudad;
}
