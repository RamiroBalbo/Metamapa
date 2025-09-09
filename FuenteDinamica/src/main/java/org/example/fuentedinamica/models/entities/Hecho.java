package org.example.fuentedinamica.models.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.ubicacion.Ubicacion;

import java.time.ZonedDateTime; import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Getter
@Setter
@Entity
public class Hecho {
    private static final long DIAS_PARA_MODIFICAR = 7;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "titulo", nullable = false)
    private String titulo;

    @Size(max = 500)
    @Column(name = "descripcion", nullable = false)
    private String descripcion;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ubicacion_id")
    private Ubicacion ubicacion;

    @Column(name = "fechaDelAconetecimiento", nullable = false)
    private ZonedDateTime fechaDelAcontecimiento;

    @Column(name = "fechaDeCarga", nullable = false)
    private ZonedDateTime fechaDeCarga;

    @Column(name = "hechoConsultado", nullable = false)
    private Boolean consultado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contribuyente_id")
    private Persona contribuyente;

    @OneToOne
    @JoinColumn(name = "multimedia_id")
    private Multimedia multimedia;

    public Hecho() {
        this.consultado = false;
    }

    public Boolean modificacionPermitida() {
        ZonedDateTime hoy = ZonedDateTime.now(ZoneId.of("UTC"));
        long diasPasados = ChronoUnit.DAYS.between(fechaDeCarga, hoy);

        return diasPasados <= DIAS_PARA_MODIFICAR;
    }
}