package org.example.orquestador.config;

import org.example.orquestador.filters.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@EnableMethodSecurity(prePostEnabled = true)
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{
        System.out.println("---Configurando Security---");

        http.
                csrf(AbstractHttpConfigurer::disable).
                sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).
                authorizeHttpRequests(auth->{
                    auth.requestMatchers("/api/auth","/api/auth/refresh","api/colecciones/filtrada"
                            ,"/api/colecciones/navegacion").permitAll();// Sin autenticacion requerida

                    auth.requestMatchers(HttpMethod.GET, "/api/hechos","/api/colecciones").permitAll();

                    auth.requestMatchers("/api/hechos/**").hasAnyRole("ADMINISTRADOR","CONTRIBUYENTE");

                    auth.requestMatchers("/api/colecciones/**","/api/colecciones/solicitudes").hasRole("ADMINISTRADOR");

                    auth.anyRequest().authenticated();
                }).
                addFilterBefore(new JwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
