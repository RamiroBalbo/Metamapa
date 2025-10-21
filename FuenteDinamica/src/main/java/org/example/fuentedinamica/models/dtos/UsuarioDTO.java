package org.example.fuentedinamica.models.dtos;

import lombok.Getter;
import lombok.Setter;
import org.example.fuentedinamica.models.entities.Persona;
import org.example.fuentedinamica.models.entities.enums.Rol;

import java.util.UUID;

@Getter
@Setter
public class UsuarioDTO {
    UUID usuarioId;
    String nombre;
    String apellido;
    Rol rol;


    public static UsuarioDTO fromEntity(Persona persona) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.setUsuarioId(persona.getId());
        dto.setNombre(persona.getNombre());
        dto.setApellido(persona.getApellido());
        dto.setRol(persona.getRol());
        return dto;
    }
}
