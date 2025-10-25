package org.example.orquestador.config;

import org.example.orquestador.filters.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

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
                    // --- 1. ENDPOINTS PÚBLICOS (acceso para todos) ---
                    auth.requestMatchers(
                            "/api/auth/registro","/api/auth/refresh","/api/auth","/api/auth/cambiar-password", // Todos los de autenticación
                            "/api/oauth2/**"  // Endpoints de OAuth2
                    ).permitAll();

                    // Permite a CUALQUIERA leer datos (usando GET)
                    auth.requestMatchers(HttpMethod.GET,
                            "/api/colecciones/**", // Cubre /colecciones, /{id}, /destacadas, /filtradas/{id}, etc.
                            "/api/colecciones",
                            "/api/hechos/{hechoId}",
                            "/api/hechosMapa",
                            "/api/categorias",
                            "/api/categorias/{id}",
                            "/api/ubicaciones/provincias",
                            "/api/ubicaciones/provincia/municipios",
                            "/api/ubicaciones/municipio/ciudades"
                    ).permitAll();

                    // Permite a CUALQUIERA enviar una solicitud de denuncia
                    auth.requestMatchers(HttpMethod.POST, "/api/hechos/solicitud/**").permitAll();

                    // --- 2. ENDPOINTS PARA USUARIOS AUTENTICADOS ---
                    auth.requestMatchers("/api/auth/roles-permisos","/api/hechos/dinamica").authenticated();

                    // --- 3. ENDPOINTS CON ROLES ESPECÍFICOS ---
                    // Permite a CONTRIBUYENTE o ADMIN crear/editar hechos
                    auth.requestMatchers(HttpMethod.POST, "/api/hechos").hasAnyRole("CONTRIBUYENTE_REGISTRADO","CONTRIBUYENTE_ANONIMO", "ADMINISTRADOR");
                    auth.requestMatchers(HttpMethod.PUT, "/api/hechos/{hechoId}").hasAnyRole("CONTRIBUYENTE_REGISTRADO", "ADMINISTRADOR");
                    auth.requestMatchers("/api/hechos/misHechos").hasAnyRole("CONTRIBUYENTE_REGISTRADO","CONTRIBUYENTE_ANONIMO");

                    // Permite SOLO a ADMIN borrar
                    // hechos y modificar colecciones (POST, PUT, DELETE, etc.)
                    auth.requestMatchers(HttpMethod.DELETE, "/api/hechos/{hechoId}").hasRole("ADMINISTRADOR");
                    auth.requestMatchers("/api/auth/registroAdmin").hasRole("ADMINISTRADOR"); // Atrapa POST, PUT, DELETE
                    auth.requestMatchers(HttpMethod.POST, "/api/colecciones/**").hasRole("ADMINISTRADOR");
                    auth.requestMatchers(HttpMethod.PUT, "/api/colecciones/**","/api/colecciones/solicitudes/**","/api/colecciones/solicitudes/{solicitudId}").hasRole("ADMINISTRADOR");
                    auth.requestMatchers(HttpMethod.DELETE, "/api/colecciones/**").hasRole("ADMINISTRADOR");
                    auth.requestMatchers(HttpMethod.POST, "/api/fuente").hasRole("ADMINISTRADOR");

                    auth.requestMatchers(
                            "/api/{coleccionId}/algoritmo",
                            "/api/solicitudes/pendientes"
                    ).hasRole("ADMINISTRADOR");

                    auth.anyRequest().authenticated();
                })
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public RoleHierarchy roleHierarchy() {
        RoleHierarchyImpl roleHierarchy = new RoleHierarchyImpl();

        String hierarchy = "ROLE_ADMINISTRADOR > ROLE_CONTRIBUYENTE_REGISTRADO\nROLE_CONTRIBUYENTE_REGISTRADO > ROLE_CONTRIBUYENTE_ANONIMO\n";
        roleHierarchy.setHierarchy(hierarchy);
        return roleHierarchy;
    }

}
