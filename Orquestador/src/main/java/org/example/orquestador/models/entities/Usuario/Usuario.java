package org.example.orquestador.models.entities.Usuario;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Collection;
import java.util.UUID;

@Getter
@Setter
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    UUID usuarioId;

    @Column(unique = true, nullable = false)
    String username;

    @Column(nullable = false)
    String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    Rol rol;

    @ElementCollection(targetClass = Permiso.class, fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_permisos", joinColumns = @JoinColumn(name = "usuario_id"))
    @Column(name = "permiso", nullable = false)
    @Enumerated(EnumType.STRING) //TODO: revisar
    Collection<Permiso> permisos;
}
