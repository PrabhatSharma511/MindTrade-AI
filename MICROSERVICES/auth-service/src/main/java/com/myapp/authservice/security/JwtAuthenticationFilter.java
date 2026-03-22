package com.myapp.authservice.security;

import com.myapp.authservice.entity.User;
import com.myapp.authservice.enums.STATUS;
import com.myapp.authservice.exception.AuthErrorCode;
import com.myapp.authservice.exception.AuthException;
import com.myapp.authservice.repository.UserRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            response.setStatus(AuthErrorCode.UNAUTHORIZED.getStatus().value());
            response.setContentType("text/plain");

            response.getWriter().write(AuthErrorCode.UNAUTHORIZED.getMessage());
            return;
        }

        String token = authHeader.substring(7);
        Claims claims = jwtUtil.validateToken(token);

        Integer userId = claims.get("userId", Integer.class);
        Integer tokenVersion = claims.get("tokenVersion", Integer.class);
        String role = claims.get("role", String.class);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AuthException(AuthErrorCode.UNAUTHORIZED));

        // 🔥 LOGOUT AFTER PASSWORD CHANGE CHECK
        if (!tokenVersion.equals(user.getTokenVersion())) {
            throw new AuthException(AuthErrorCode.UNAUTHORIZED);
        }

        if (user.getStatus() != STATUS.ACTIVE) {
            throw new AuthException(AuthErrorCode.USER_NOT_ACTIVE);
        }

        // Put auth into SecurityContext (needed for hasRole)
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + role))
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/auth/login")
                || path.startsWith("/auth/signup")
                || path.startsWith("/auth/send-mobile-otp")
                || path.startsWith("/auth/send-email-otp")
                || path.startsWith("/auth/verify-mobile-otp")
                || path.startsWith("/auth/verify-email-otp");
    }
}
