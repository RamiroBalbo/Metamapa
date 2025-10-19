package org.example.orquestador.models.repositories;

import org.example.orquestador.models.entities.Usuario.AuthProvider;
import org.example.orquestador.models.entities.Usuario.Rol;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, UUID> {
    Optional<Usuario> findByUsername(String username);
    Boolean existsByUsername(String username);
    Optional<Usuario> findByAuthProviderAndUsername(AuthProvider authProvider, String username);
    Boolean existsByRol(Rol rol);
}
