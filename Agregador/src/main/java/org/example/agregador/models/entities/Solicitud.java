package org.example.agregador.models.entities;

    import jakarta.persistence.*;
    import lombok.Getter;
    import lombok.NoArgsConstructor;
    import lombok.Setter;
    import org.example.agregador.models.entities.Personas.Persona;

    import java.time.LocalDate;
    import java.util.UUID;

    @Getter
    @Setter
    @NoArgsConstructor
    public class Solicitud {

        private static final int MAX_CARACTERES_DESCRIPCION = 500;

        private UUID solicitudId;

        private Hecho hecho;

        private String descripcion;

        private Estado estado;

        private Persona persona;

        private LocalDate fechaResolucion;

        public Boolean descripcionValida() {
            return descripcion.length() <= MAX_CARACTERES_DESCRIPCION;
        }

        public Solicitud(Hecho hecho, String descripcion, Persona persona) {
            this.hecho = hecho;
            this.descripcion = descripcion;
            this.persona = persona;
            this.estado = Estado.Pendiente;
        }
    }