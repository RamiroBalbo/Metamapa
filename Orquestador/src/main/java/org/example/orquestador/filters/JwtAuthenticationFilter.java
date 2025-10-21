package org.example.orquestador.filters;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.orquestador.models.entities.Usuario.Usuario;
import org.example.orquestador.models.repositories.UsuarioRepository;
import org.example.orquestador.utils.InicializadorAdmin;
import org.example.orquestador.utils.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();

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

        logger.info("[Filtro JWT] Evaluando request: {} {}", method, path);

        if (
                path.startsWith("/api/oauth2/") || (method.equals("POST") && path.startsWith("/api/hechos/solicitud/"))) {
            logger.info("[Filtro JWT] Se omite autenticación para endpoint de auth: {}", path);
            return true;
        }

        logger.info("[Filtro JWT] Se aplicará autenticación al request: {} {}", method, path);
        return false;
    }
}