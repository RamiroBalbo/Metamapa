package org.example.agregador.models.entities;

    import jakarta.persistence.*;
    import lombok.Getter;
    import lombok.NoArgsConstructor;
    import lombok.Setter;
    import org.example.agregador.models.entities.Personas.Contribuyente;

    import java.time.LocalDate;
    import java.util.UUID;

    @Entity
    @Getter
    @Setter
    @NoArgsConstructor
    public class Solicitud {

        private static final int MAX_CARACTERES_DESCRIPCION = 500;

        @Id
        private UUID solicitudId;

        @ManyToOne
        @JoinColumn(name = "hecho_id")
        private Hecho hecho;

        @Column(length = MAX_CARACTERES_DESCRIPCION)
        private String descripcion;

        @Enumerated(EnumType.STRING)
        private Estado estado;

        @ManyToOne
        @JoinColumn(name = "contribuyente_id")
        private Contribuyente contribuyente;

        private LocalDate fechaResolucion;

        public Boolean descripcionValida() {
            return descripcion.length() <= MAX_CARACTERES_DESCRIPCION;
        }

        public Solicitud(Hecho hecho, String descripcion, Contribuyente contribuyente) {
            this.hecho = hecho;
            this.descripcion = descripcion;
            this.contribuyente = contribuyente;
            this.estado = Estado.Pendiente;
            this.solicitudId = UUID.randomUUID();
        }
    }