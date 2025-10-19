package org.example.orquestador.controllers;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.example.orquestador.models.dto.AuthResponseDTO;
import org.example.orquestador.models.dto.RefreshRequest;
import org.example.orquestador.models.dto.TokenResponse;
import org.example.orquestador.models.entities.Usuario.AuthProvider;
import org.example.orquestador.models.entities.Usuario.Rol;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.example.orquestador.models.repositories.UsuarioRepository;
import org.example.orquestador.services.impl.LoginService;
import org.example.orquestador.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/oauth2")
public class OAuthController {

    private static final Logger logger = LoggerFactory.getLogger(OAuthController.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LoginService loginService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> loginOAuth(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String providerStr = body.get("authProvider"); // viene del frontend

        if (username == null || username.trim().isEmpty() || providerStr == null) {
            return ResponseEntity.badRequest().build();
        }

        // Convertir a AuthProvider sin usar valueOf directamente
        AuthProvider provider = null;
        for (AuthProvider p : AuthProvider.values()) {
            if (p.name().equalsIgnoreCase(providerStr)) {
                provider = p;
                break;
            }
        }
        if (provider == null) {
            return ResponseEntity.badRequest().build();
        }

        Optional<Usuario> existingUser = usuarioRepository.findByAuthProviderAndUsername(provider, username);
        Usuario user;

        if (existingUser.isEmpty()) {
            user = new Usuario();
            user.setUsername(username);
            user.setAuthProvider(provider);
            user.setRol(Rol.CONTRIBUYENTE_REGISTRADO);
            usuarioRepository.save(user);
            logger.info("Nuevo usuario OAuth2 registrado: {} (Proveedor: {})", username, provider);
        } else {
            user = existingUser.get();
            logger.info("Usuario OAuth2 existente: {} (Proveedor: {})", user.getUsername(), user.getAuthProvider());
        }

        String accessToken = loginService.generarAccessToken(username);
        String refreshToken = loginService.generarRefreshToken(username);

        AuthResponseDTO response = AuthResponseDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();

        return ResponseEntity.ok(response);
    }


    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshOAuth2(@RequestBody RefreshRequest request) {
        try {
            String refreshToken = request.getRefreshToken();
            if (refreshToken == null || refreshToken.trim().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // Validar token
            String username = JwtUtil.validarToken(refreshToken);
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(JwtUtil.getKey())
                    .build()
                    .parseClaimsJws(refreshToken)
                    .getBody();

            if (!"refresh".equals(claims.get("type"))) {
                return ResponseEntity.badRequest().build();
            }

            // Generar nuevo access token
            String newAccessToken = JwtUtil.generarAccessToken(username);
            TokenResponse response = new TokenResponse(newAccessToken, refreshToken);

            logger.info("El usuario {} renovó su sesión OAuth2. Nuevo accessToken: {}", username, newAccessToken);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error al refrescar token OAuth2", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}
