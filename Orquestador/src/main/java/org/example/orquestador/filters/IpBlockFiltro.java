package org.example.orquestador.filters;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.orquestador.controllers.OrquestadorController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@Order(2) // Se ejecuta después del Rate Limit
public class IpBlockFiltro implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(IpBlockFiltro.class);

    private final List<String> blacklistedIps = Arrays.asList(
            //NO PONER LOCALHOST PLS
            "192.168.1.200",
            "10.0.0.66"
            //QUE NADIE PONGA LOCALHOST O 127.0.0.1 SINO QUEDAN AFUERA JAJAJA
    );

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;

        String clientIp = getClientIp(request);


        if (blacklistedIps.contains(clientIp)) {
            logger.warn(" Acceso bloqueado para IP maliciosa: {}", clientIp);

            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"message\": \"Acceso denegado: Tu dirección IP ha sido bloqueada.\"}");
            return;
        }


        filterChain.doFilter(servletRequest, servletResponse);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0];
        }
        return request.getRemoteAddr();
    }
}