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
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> {
                    // --- ENDPOINTS PÚBLICOS (NO REQUIEREN AUTENTICACIÓN) ---
                    auth.requestMatchers("/api/auth/**").permitAll();

        http.
                csrf(AbstractHttpConfigurer::disable).
                sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).
                authorizeHttpRequests(auth->{
                    auth.requestMatchers("/api/oauth2/login", "/api/oauth2/refresh", "/api/auth","/api/auth/refresh","/api/auth/registro","/api/colecciones/filtradas/{coleccionId}"
                            ,"/api/colecciones/navegacion","/api/hechos/solicitud/{hechoId}", "/api/colecciones/destacadas").permitAll();// Sin autenticacion requerida

                    auth.requestMatchers(HttpMethod.GET,
                            "/api/colecciones/destacadas",
                            "/api/colecciones/**",
                            "/api/hechos/{hechoId}",
                            "/api/hechosMapa",
                            "/api/categorias"
                    ).permitAll();
                    // Permite a CUALQUIERA enviar una solicitud de eliminación
                    auth.requestMatchers(HttpMethod.POST, "/api/hechos/solicitud/{hechoId}").permitAll();
                    // --- ENDPOINTS PROTEGIDOS ---

                    // Requiere estar autenticado para ver roles/permisos
                    auth.requestMatchers("/api/auth/user/roles-permisos").authenticated();

                    // Permite a CONTRIBUYENTE o ADMIN subir/editar hechos
                    auth.requestMatchers(HttpMethod.POST, "/api/hechos").hasAnyRole("CONTRIBUYENTE", "ADMINISTRADOR");
                    auth.requestMatchers(HttpMethod.PUT, "/api/hechos/{hechoId}").hasAnyRole("CONTRIBUYENTE", "ADMINISTRADOR");

                    // Permite SOLO a ADMIN borrar hechos y modificar colecciones (POST, PUT, DELETE)
                    auth.requestMatchers("/api/hechos/{hechoId}").hasRole("ADMINISTRADOR"); // DELETE
                    auth.requestMatchers("/api/colecciones/**").hasRole("ADMINISTRADOR"); // POST, PUT, DELETE, etc.
                    auth.requestMatchers(
                            "/api/fuente",
                            "/api/{coleccionId}/algoritmo",
                            "/api/solicitudes/pendientes"
                    ).hasRole("ADMINISTRADOR");

                    // Cualquier otra petición no definida arriba debe estar autenticada
                    auth.anyRequest().authenticated();
                })
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
