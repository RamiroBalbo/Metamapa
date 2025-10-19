package org.example.orquestador.services;

import org.example.orquestador.models.dto.CambioPasswordDTO;
import org.example.orquestador.models.dto.RegistroAdminDTO;
import org.example.orquestador.models.dto.RegistroDTO;
import org.example.orquestador.models.dto.UserRolesPermissionsDTO;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.springframework.http.ResponseEntity;

public interface ILoginService {
    Usuario autenticarUsuario(String username, String password);
    String generarAccessToken(String username);
    String generarRefreshToken(String username);
    void registroApi(RegistroDTO registroDTO); //registro dto falta
    UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String username);

    void registroAdminApi(RegistroAdminDTO registroDTO,boolean adminInicial);
    void cambiarPassword(CambioPasswordDTO dto);
}
