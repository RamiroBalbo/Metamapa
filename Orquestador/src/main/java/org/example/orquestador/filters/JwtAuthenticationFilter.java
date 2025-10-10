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
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

public class JwtAuthenticationFilter extends OncePerRequestFilter{

    private UsuarioRepository usuarioRepository; // falta la inyeccion

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if(header != null && header.startsWith("Bearer ")){
            String token = header.substring(7);
            try{
                String username = JwtUtil.validarToken(token);
                Usuario usuario = usuarioRepository.findByNombreDeUsuario(username).get();
                var auth = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority(usuario.getRol().toString())) // Inyectar repositorio, buscar al usuario e inyectar los roles. O si esta en el token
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
}
