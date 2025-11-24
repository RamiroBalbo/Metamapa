package org.example.orquestador.models.dto;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.example.orquestador.models.entities.Usuario.AuthProvider;
import org.example.orquestador.models.entities.Usuario.Permiso;
import org.example.orquestador.models.entities.Usuario.Rol;
import org.example.orquestador.models.entities.Usuario.Usuario;

import java.util.Collection;
import java.util.UUID;

@Getter
@Setter
public class UsuarioDTO {
    UUID usuarioId;
    String nombre;
    String apellido;
    Rol rol;


    public static UsuarioDTO fromEntity(Usuario usuario) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setUsuarioId(usuario.getUsuarioId());
        dto.setNombre(usuario.getNombre());
        dto.setApellido(usuario.getApellido());
        dto.setRol(usuario.getRol());
        return dto;
    }
}
