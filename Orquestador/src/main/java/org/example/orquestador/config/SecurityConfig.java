package org.example.orquestador.config;

import org.example.orquestador.filters.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

@EnableMethodSecurity(prePostEnabled = true)
@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        System.out.println("---Configurando Security---");

        http.
                csrf(AbstractHttpConfigurer::disable).
                sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).
                authorizeHttpRequests(auth->{
                    auth.requestMatchers("/api/oauth2/login", "/api/oauth2/refresh", "/api/auth","/api/auth/refresh","/api/auth/registro","/api/colecciones/filtradas/{coleccionId}"
                            ,"/api/colecciones/navegacion","/api/hechos/solicitud/{hechoId}", "/api/colecciones/destacadas").permitAll();// Sin autenticacion requerida

                    auth.requestMatchers(HttpMethod.GET,"/api/hechosMapa", "/api/colecciones","/api/hechos/{hechoId}").permitAll(); // especificamente para el get

                    auth.requestMatchers("/api/hechos","/api/hechos/{hechoId}").hasAnyRole("ADMINISTRADOR","CONTRIBUYENTE");

                    auth.requestMatchers("/api/colecciones","/api/colecciones/solicitudes",
                            "/api/colecciones/{coleccionId}","/api/fuente","/api/{coleccionId}/algoritmo").hasRole("ADMINISTRADOR");

                    auth.requestMatchers("/api/auth/user/roles-permisos").authenticated();

                    auth.anyRequest().authenticated();
                }).
                addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
