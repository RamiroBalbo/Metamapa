package org.example.orquestador.controllers;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import lombok.RequiredArgsConstructor;
import org.example.orquestador.exceptions.UsuarioAlreadyExistsException;
import org.example.orquestador.models.dto.*;
import org.example.orquestador.exceptions.NotFoundException;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.example.orquestador.services.ILoginService;
import org.example.orquestador.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private ILoginService loginService;

    @PostMapping()
    public ResponseEntity<AuthResponseDTO> loginApi(@RequestBody Map<String, String> credentials){
        try{
            String username = credentials.get("username");
            String password = credentials.get("password");

            //Validacion basica de credenciales
            if(username==null||username.trim().isEmpty() ||
               password==null||password.trim().isEmpty()){
               return ResponseEntity.badRequest().build();
            }

            Usuario usuario = loginService.autenticarUsuario(username, password);

            if (usuario.isDebeCambiarPassword()) {
                throw new DebeCambiarPasswordException("Debe cambiar su contraseña antes de continuar");
            }

            // Generar tokens

            String accessToken = loginService.generarAccessToken(username);
            String refreshToken = loginService.generarRefreshToken(username);

            AuthResponseDTO response = AuthResponseDTO.builder().accessToken(accessToken).refreshToken(refreshToken).build();

            logger.info("El usuario {} esta logeado. El token generado es: {}", username, accessToken);

            return ResponseEntity.ok(response);
        }catch(NotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshApi(@RequestBody RefreshRequest request){
        try{
            String username = JwtUtil.validarToken(request.getRefreshToken());

            //Validar que el token sea de tipo refresh
            Claims claims = Jwts.parserBuilder().
                    setSigningKey(JwtUtil.getKey()).build().parseClaimsJws(request.getRefreshToken()).getBody();

            if(!"refresh".equals(claims.get("type"))){
                return ResponseEntity.badRequest().build();
            }

            String newAccessToken = JwtUtil.generarAccessToken(username);
            TokenResponse response = new TokenResponse(newAccessToken, request.getRefreshToken());

            logger.info("El usuario {} esta registrado y logueado. El token generado es: {}", username, newAccessToken);

            return ResponseEntity.ok(response);
        }catch(Exception e){
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/registro")
    public ResponseEntity<AuthResponseDTO> registroApi(@RequestBody RegistroDTO registroDTO){
        System.out.println("Llegó request para registrarse: " + registroDTO);
        try {
            loginService.registroApi(registroDTO);

            String accessToken = loginService.generarAccessToken(registroDTO.getUsername());
            String refreshToken = loginService.generarRefreshToken(registroDTO.getUsername());

            AuthResponseDTO response = AuthResponseDTO.builder().accessToken(accessToken).refreshToken(refreshToken).build();

            logger.info("El usuario {} esta registrado. El token generado es: {}", registroDTO.getUsername(), accessToken);

            return ResponseEntity.ok(response);

        } catch (UsuarioAlreadyExistsException e){
            logger.error("El usuario {} ya existe", registroDTO.getUsername());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            logger.error("Error inesperado al registrar el usuario {}", registroDTO.getUsername(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/registroAdmin")
    public ResponseEntity<AuthResponseDTO> registroAdminApi(@RequestBody RegistroAdminDTO registroAdminDTO){
        System.out.println("Llegó request para registrarse: " + registroAdminDTO);
        try {

            loginService.registroAdminApi(registroAdminDTO,false);

            String accessToken = loginService.generarAccessToken(registroAdminDTO.getUsername());
            String refreshToken = loginService.generarRefreshToken(registroAdminDTO.getUsername());

            AuthResponseDTO response = AuthResponseDTO.builder().accessToken(accessToken).refreshToken(refreshToken).build();

            logger.info("El usuario {} esta registrado como admin. El token generado es: {}", registroAdminDTO.getUsername(), accessToken);

            return ResponseEntity.ok(response);

        } catch (UsuarioAlreadyExistsException e){
            logger.error("El usuario {} ya existe como admin", registroAdminDTO.getUsername());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            logger.error("Error inesperado al registrar el usuario {}", registroAdminDTO.getUsername(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/user/roles-permisos")
    public ResponseEntity<UserRolesPermissionsDTO> getUserRolesAndPermissions(Authentication authentication) {
        System.out.println("Llego request para obtener roles y permisos: " + authentication);
        try {
            String username = authentication.getName();
            UserRolesPermissionsDTO response = loginService.obtenerRolesYPermisosUsuario(username);
            return ResponseEntity.ok(response);
        } catch (NotFoundException e) {
            logger.error("Usuario no encontrado", e);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            logger.error("Error al obtener roles y permisos del usuario", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/auth/cambiar-password")
    public ResponseEntity<?> cambiarPassword(@RequestBody CambioPasswordDTO dto) {
        loginService.cambiarPassword(dto);
        return ResponseEntity.ok("Contraseña actualizada correctamente");
    }


    public static class DebeCambiarPasswordException extends RuntimeException {
        public DebeCambiarPasswordException(String mensaje) {
            super(mensaje);
        }
    }

    @ExceptionHandler(DebeCambiarPasswordException.class)
    public ResponseEntity<Map<String, String>> handleDebeCambiarPassword(DebeCambiarPasswordException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("mensaje", e.getMessage()));
    }
}
