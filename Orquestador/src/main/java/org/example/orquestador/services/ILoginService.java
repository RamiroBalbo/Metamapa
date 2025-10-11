package org.example.orquestador.services;

import org.example.orquestador.models.dto.RegistroDTO;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.springframework.http.ResponseEntity;

public interface ILoginService {
    Usuario autenticarUsuario(String username, String password);
    String generarAccessToken(String username);
    String generarRefreshToken(String username);
    ResponseEntity<String> registroApi(RegistroDTO registroDTO); //registro dto falta
}
