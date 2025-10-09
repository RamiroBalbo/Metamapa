package org.example.orquestador.models.repositories;

import org.example.orquestador.models.entities.Usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    public Optional<Usuario> findByNombreDeUsuario(String username);
}
