package com.myapp.authservice.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class GatewaySecretFilter extends OncePerRequestFilter {

    private final String GATEWAY_SECRET = "VERY_SECRET_GATEWAY_KEY";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String secret = request.getHeader("X-GATEWAY-SECRET");
        System.out.println("Request URI in AuthService: " + request.getRequestURI());
        if (!GATEWAY_SECRET.equals(secret)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("text/plain");
            response.getWriter().write("Invalid or missing security header");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
