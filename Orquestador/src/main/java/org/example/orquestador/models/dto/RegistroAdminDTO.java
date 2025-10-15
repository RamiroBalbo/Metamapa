package org.example.orquestador.models.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.orquestador.models.entities.Usuario.Permiso;
import org.example.orquestador.models.entities.Usuario.Rol;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistroAdminDTO {
    String username; //unico
    String password;
    String nombre;
    String apellido;
    //id del admin que lo creo (para despues)
    Rol rol;
    List<Permiso> permisos;
}
