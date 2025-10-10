package org.example.orquestador.models.entities.Usuario;

import lombok.Getter;
import lombok.Setter;

import java.util.Collection;
import java.util.UUID;

@Getter
@Setter
public class Usuario {
    UUID usuarioId;
    String username;
    String password;
    Rol rol;
    Collection<Permiso> permisos;
}
