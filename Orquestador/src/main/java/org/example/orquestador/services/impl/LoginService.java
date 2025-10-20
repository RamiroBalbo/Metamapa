package org.example.orquestador.services.impl;

import org.example.orquestador.controllers.AuthController;
import org.example.orquestador.exceptions.NotFoundException;
import org.example.orquestador.exceptions.UsuarioAlreadyExistsException;
import org.example.orquestador.models.dto.CambioPasswordDTO;
import org.example.orquestador.models.dto.RegistroAdminDTO;
import org.example.orquestador.models.dto.RegistroDTO;
import org.example.orquestador.models.dto.UserRolesPermissionsDTO;
import org.example.orquestador.models.entities.Usuario.AuthProvider;
import org.example.orquestador.models.entities.Usuario.Permiso;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.example.orquestador.models.repositories.UsuarioRepository;
import org.example.orquestador.services.ILoginService;
import org.example.orquestador.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import static org.example.orquestador.models.entities.Usuario.Rol.*;

@Service
public class LoginService implements ILoginService {

    private static final Logger logger = LoggerFactory.getLogger(LoginService.class);
    @Autowired
    private UsuarioRepository usuariosRepository;

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public LoginService(UsuarioRepository usuariosRepository){
        this.usuariosRepository = usuariosRepository;
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public Usuario autenticarUsuario(String username, String password) {
        Optional<Usuario> usuarioOptional= usuariosRepository.findByUsername(username);
        if(usuarioOptional.isEmpty()){
            logger.info("Usuario vacio");
            throw new NotFoundException("Usuario",username);
        }

        Usuario usuario = usuarioOptional.get();

        //Verificar la contraseña ocn BCrypt
        if(!bCryptPasswordEncoder.matches(password, usuario.getPassword())){
            logger.info("Contraseña incorrecta");
            logger.info(password);
            logger.info(usuario.getPassword());
            throw new NotFoundException("Usuario",username);
        }
        return usuario;
    }

    @Override
    public String generarAccessToken(String username) {
        return JwtUtil.generarAccessToken(username);
    }

    @Override
    public String generarRefreshToken(String username) {
        return JwtUtil.generarRefreshToken(username);
    }

    @Override
    public void registroApi(RegistroDTO registroDTO) throws UsuarioAlreadyExistsException{
        if (usuariosRepository.existsByUsername(registroDTO.getUsername())) {
            throw new UsuarioAlreadyExistsException(registroDTO.getUsername());
        }

        String passwordCodificada = bCryptPasswordEncoder.encode(registroDTO.getPassword());

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUsername(registroDTO.getUsername());
        nuevoUsuario.setPassword(passwordCodificada);

        boolean esAnonimo = (registroDTO.getNombre() == null || registroDTO.getNombre().isBlank()) &&
                (registroDTO.getApellido() == null || registroDTO.getApellido().isBlank());

        if (!esAnonimo) {
            nuevoUsuario.setNombre(registroDTO.getNombre());
            nuevoUsuario.setApellido(registroDTO.getApellido());
            nuevoUsuario.setRol(CONTRIBUYENTE_REGISTRADO);
            nuevoUsuario.setAuthProvider(AuthProvider.local);
            nuevoUsuario.setDebeCambiarPassword(false);
        } else { // es anónimo
            nuevoUsuario.setRol(CONTRIBUYENTE_ANONIMO);
        }

        switch (nuevoUsuario.getRol()) {
            case CONTRIBUYENTE_ANONIMO -> nuevoUsuario.setPermisos(List.of(
                    Permiso.SUBIR_HECHO,
                    Permiso.SOLICITAR_ELIMINACION
            ));
            case CONTRIBUYENTE_REGISTRADO -> nuevoUsuario.setPermisos(List.of(
                    Permiso.SUBIR_HECHO,
                    Permiso.EDITAR_HECHO,
                    Permiso.SOLICITAR_ELIMINACION
            ));
        }

        System.out.println("Creando nuevo usuario: " + nuevoUsuario.getUsername());
        Usuario usuario = usuariosRepository.save(nuevoUsuario);
        if (usuario == null) {
            System.out.println("No se pudo crear el usuario");
            throw new RuntimeException("No se pudo crear el usuario");
        }
        System.out.println("Usuario creado: " + usuario.getUsername());
    }

    @Override
    public void registroAdminApi(RegistroAdminDTO registroDTO,boolean esAdminInicial) throws UsuarioAlreadyExistsException{
        if (usuariosRepository.existsByUsername(registroDTO.getUsername())) {
            throw new UsuarioAlreadyExistsException(registroDTO.getUsername());
        }

        String passwordCodificada = bCryptPasswordEncoder.encode(registroDTO.getPassword());

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUsername(registroDTO.getUsername());
        nuevoUsuario.setPassword(passwordCodificada);

        nuevoUsuario.setNombre(registroDTO.getNombre());
        nuevoUsuario.setApellido(registroDTO.getApellido());
        nuevoUsuario.setPermisos(List.of(
                Permiso.SUBIR_HECHO,
                Permiso.EDITAR_HECHO,
                Permiso.SOLICITAR_ELIMINACION,
                Permiso.ELIMINAR_HECHO,
                Permiso.CAMBIAR_SOLICITUD,
                Permiso.IMPORTAR_ARCHIVO,
                Permiso.SUBIR_COLECCION,
                Permiso.ELIMINAR_COLECCION
            ));

        System.out.println("Creando nuevo usuario: " + nuevoUsuario.getUsername());

        nuevoUsuario.setRol(ADMINISTRADOR);
        nuevoUsuario.setDebeCambiarPassword(esAdminInicial);
        Usuario usuario = usuariosRepository.save(nuevoUsuario);

        if (usuario == null) {
            System.out.println("No se pudo crear el usuario");
            throw new RuntimeException("No se pudo crear el usuario");
        }
        System.out.println("Usuario creado: " + usuario.getUsername());
    }

    public UserRolesPermissionsDTO obtenerRolesYPermisosUsuario(String username) {
        Optional<Usuario> usuarioOpt = usuariosRepository.findByUsername(username);

        if (usuarioOpt.isEmpty()) {
            throw new NotFoundException("Usuario", username);
        }

        Usuario usuario = usuarioOpt.get();

        return UserRolesPermissionsDTO.builder()
                .username(usuario.getUsername())
                .rol(usuario.getRol())
                .permisos((List<Permiso>) usuario.getPermisos())
                .build();
    }

    public void cambiarPassword(CambioPasswordDTO dto) {
        System.out.print("Entrando al cambio de contraseña");
        Usuario usuario;

        try {
             usuario = usuariosRepository.findByUsername(dto.getUsername())
                    .orElseThrow(() -> new NotFoundException("Usuario", dto.getUsername()));
        } catch (NotFoundException e){
            logger.info("Excepcion al buscar usuario en repo");
            throw e;
        }

        if (!bCryptPasswordEncoder.matches(dto.getOldPassword(), usuario.getPassword())) {
            logger.info("Contraseña incorrecta en el cambio");
            throw new RuntimeException("La contraseña actual no coincide");
        }

        usuario.setPassword(bCryptPasswordEncoder.encode(dto.getNewPassword()));
        usuario.setDebeCambiarPassword(false);
        usuariosRepository.saveAndFlush(usuario);
    }
}
