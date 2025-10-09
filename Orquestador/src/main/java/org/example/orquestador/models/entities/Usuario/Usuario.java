package org.example.orquestador.models.entities.Usuario;

import lombok.Getter;
import lombok.Setter;

import java.util.Collection;

@Getter
@Setter
public class Usuario {
    String username;
    String password;
    Rol rol;
    Collection<Permiso> permisos;
}
