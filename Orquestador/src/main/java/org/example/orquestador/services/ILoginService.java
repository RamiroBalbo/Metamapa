package org.example.orquestador.services;

import org.example.orquestador.models.entities.Usuario.Usuario;

public interface ILoginService {
    public Usuario autenticarUsuario(String username, String password);
    public String generarAccessToken(String username);
    public String generarRefreshToken(String username);
}
