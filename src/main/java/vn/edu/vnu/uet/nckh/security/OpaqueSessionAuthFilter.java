package vn.edu.vnu.uet.nckh.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

final class OpaqueSessionAuthFilter extends OncePerRequestFilter {
    private final SessionTokenStore sessions;

    OpaqueSessionAuthFilter(SessionTokenStore sessions) {
        this.sessions = sessions;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getServletPath().startsWith("/api/v1/")
                || request.getServletPath().equals("/api/v1/auth/login")
                || request.getServletPath().equals("/api/v1/auth/csrf");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            var cookies = request.getCookies();
            if (cookies != null) {
                String token = Arrays.stream(cookies)
                        .filter(cookie -> cookie.getName().equals(SessionTokenStore.COOKIE))
                        .map(Cookie::getValue)
                        .findFirst()
                        .orElse(null);
                var principal =
                        sessions.authenticate(token, !request.getServletPath().endsWith("/stream"));
                if (principal != null) {
                    var authorities = principal.roles().stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                            .toList();
                    SecurityContextHolder.getContext()
                            .setAuthentication(
                                    UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities));
                }
            }
            chain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
