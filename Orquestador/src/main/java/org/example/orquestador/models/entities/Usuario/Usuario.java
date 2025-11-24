package org.example.orquestador.models.entities.Usuario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Collection;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    UUID usuarioId;

    @Column(name = "auth_provider")
    @Enumerated(EnumType.STRING)
    AuthProvider authProvider;

    @Column(name = "username" ,unique = true, nullable = false)
    String username;

    @Column(name = "password")
    String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol",nullable=false)
    Rol rol;

    @Column()
    String nombre;

    @Column()
    String apellido;

    private boolean debeCambiarPassword = false;

    @ElementCollection(targetClass = Permiso.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_permisos", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "permiso", nullable = false)
    @Enumerated(EnumType.STRING)
    Collection<Permiso> permisos;
}
