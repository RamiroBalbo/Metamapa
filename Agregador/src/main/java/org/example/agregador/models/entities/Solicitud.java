package org.example.agregador.models.entities;

    import jakarta.persistence.*;
    import lombok.Getter;
    import lombok.NoArgsConstructor;
    import lombok.Setter;
    import org.example.agregador.models.entities.Personas.Persona;

    import java.time.ZonedDateTime; import java.time.ZoneId;
    import java.util.UUID;

    @Getter
    @Setter
    @NoArgsConstructor
    @Entity
    @Table(name = "Solicitud")
    public class Solicitud {

        @Transient
        private static final int MAX_CARACTERES_DESCRIPCION = 500;


        @Id
        @GeneratedValue(strategy = GenerationType.UUID)
        private UUID solicitudId;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "hecho_id", nullable = false)
        private Hecho hecho;

        @Column(name = "Descripcion", nullable = true)
        private String descripcion;

        @Enumerated(EnumType.STRING)
        @Column(name = "Estado", nullable = false)
        private Estado estado;

        @ManyToOne(fetch = FetchType.LAZY,cascade = CascadeType.PERSIST)
        @JoinColumn(name = "denunciante_id", nullable = true)
        private Persona persona;
        //TODO: NO USAMOS LOGICA DE PERSONA EN AGREGADOR, ES MAS FACIL GUARDAR EL NOMBRE DE USUARIO Y LISTO

        @Column(name = "ContribuyenteUsuario", nullable = true, unique = false)
        private String contribuyenteUsuario;

        @Column(name = "FechaResolucion", nullable = true)
        private ZonedDateTime fechaResolucion;

        public Boolean descripcionValida() {
            return descripcion.length() <= MAX_CARACTERES_DESCRIPCION;
        }

        public Solicitud(Hecho hecho, String descripcion, String Username) {
            this.hecho = hecho;
            this.descripcion = descripcion;
            this.contribuyenteUsuario = Username;
            //this.persona = persona;
            this.estado = Estado.Pendiente;
        }
    }