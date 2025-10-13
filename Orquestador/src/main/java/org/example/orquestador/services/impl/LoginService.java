package org.example.orquestador.services.impl;

import org.example.orquestador.exceptions.NotFoundException;
import org.example.orquestador.models.dto.RegistroDTO;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.example.orquestador.models.repositories.UsuarioRepository;
import org.example.orquestador.services.ILoginService;
import org.example.orquestador.utils.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static org.example.orquestador.models.entities.Usuario.Rol.CONTRIBUYENTE;

@Service
public class LoginService implements ILoginService {

    private final UsuarioRepository usuariosRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public LoginService(UsuarioRepository usuariosRepository){
        this.usuariosRepository = usuariosRepository;
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public Usuario autenticarUsuario(String username, String password) {
        Optional<Usuario> usuarioOptional= usuariosRepository.findByNombreDeUsuario(username);
        if(usuarioOptional.isEmpty()){
            throw new NotFoundException("Usuario",username);
        }

        Usuario usuario = usuarioOptional.get();

        //Verificar la contraseña ocn BCrypt
        if(!bCryptPasswordEncoder.matches(password, usuario.getPassword())){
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
    public ResponseEntity<String> registroApi(RegistroDTO registroDTO) {
        if (usuariosRepository.existsByUsername(registroDTO.getUsername())) {
            throw new RuntimeException("Usuario ya registrado");
        }

        String passwordCodificada = bCryptPasswordEncoder.encode(registroDTO.getContrasenia());

        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUsername(registroDTO.getUsername());
        nuevoUsuario.setPassword(passwordCodificada);
        if(registroDTO.getNombre()!=null){
            nuevoUsuario.setNombre(registroDTO.getNombre());
        }
        if(registroDTO.getApellido()!=null){
            nuevoUsuario.setApellido(registroDTO.getApellido());
        }
        nuevoUsuario.setRol(CONTRIBUYENTE);
        usuariosRepository.save(nuevoUsuario);

        String token = JwtUtil.generarAccessToken(nuevoUsuario.getUsername());

        return ResponseEntity.ok(token);
    }

}
