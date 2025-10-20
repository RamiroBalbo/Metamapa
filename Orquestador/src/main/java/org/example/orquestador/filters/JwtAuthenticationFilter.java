package org.example.orquestador.filters;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.example.orquestador.models.repositories.UsuarioRepository;
import org.example.orquestador.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter{

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        System.out.println("Header: " + header);
        if(header != null && header.startsWith("Bearer ")){
            String token = header.substring(7);
            try{
                String username = JwtUtil.validarToken(token);
                Usuario usuario = usuarioRepository.findByUsername(username).get();
                var auth = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().toString())) // Inyectar repositorio, buscar al usuario e inyectar los roles. O si esta en el token
                ); // Creo que va asi
                SecurityContextHolder.getContext().setAuthentication(auth);
            }catch(Exception e){
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token invalido");
                return;
            }
        }else{
            System.out.println("No hay token de autorizacion");
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        String method = request.getMethod();


        if (path.equals("/api/auth/registro") ||
                path.equals("/api/auth/refresh") ||
                path.equals("/api/auth") ||
                path.equals("/api/auth/cambiar-password") ||
                path.startsWith("/api/oauth2/")) {
            return true;
        }


        if (method.equals("GET")) {
            if (path.startsWith("/api/colecciones") || // Cubre /api/colecciones y /api/colecciones/**
                    path.matches("/api/hechos/[^/]+") || // Cubre /api/hechos/{hechoId}
                    path.equals("/api/hechosMapa") ||
                    path.equals("/api/categorias")) {
                return true;
            }
        }

        if (method.equals("POST")) {
            if (path.matches("/api/hechos/solicitud/[^/]+")) {
                return true;
            }
        }

        return false;
    }
}