package vn.edu.vnu.uet.nckh.security;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.context.NullSecurityContextRepository;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import vn.edu.vnu.uet.nckh.persistence.UserDB;

@Configuration
@EnableMethodSecurity
class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }

    @Bean
    AuthenticationProvider localAuthentication(UserDB users, PasswordEncoder bcrypt) {
        var provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(name -> {
            var row = users.findByUsername(name);
            if (row == null) throw new UsernameNotFoundException("Tài khoản không hợp lệ.");
            return User.withUsername(row.get("username").toString())
                    .password(row.get("password_hash").toString())
                    .disabled(!"ACTIVE".equals(row.get("status")))
                    .roles(users.roles(row.get("account_id").toString()).toArray(String[]::new))
                    .build();
        });
        provider.setPasswordEncoder(bcrypt);
        return provider;
    }

    @Bean
    SecurityFilterChain api(
            HttpSecurity http,
            SessionTokenStore sessions,
            SecurityIntrusionRecorder recorder,
            @Value("${nckh.cookies-secure}") boolean secure)
            throws Exception {
        var csrf = new CookieCsrfTokenRepository();
        csrf.setHeaderName("X-CSRF-TOKEN");
        csrf.setCookieCustomizer(cookie -> cookie.path("/").secure(secure).sameSite("Lax"));
        var cvPreview = new AntPathRequestMatcher("/api/v1/profile/cv/*/preview", "GET");
        var applicantCvPreview = new AntPathRequestMatcher("/api/v1/registrations/*/files/*/preview", "GET");
        var chatPreview = new AntPathRequestMatcher("/api/v1/workspaces/*/messages/*/file/preview", "GET");
        return http.sessionManagement(c -> c.disable())
                .securityContext(c -> c.securityContextRepository(new NullSecurityContextRepository()))
                .requestCache(c -> c.disable())
                .formLogin(c -> c.disable())
                .httpBasic(c -> c.disable())
                .logout(c -> c.disable())
                .headers(c -> c.frameOptions(frame -> frame.disable()).addHeaderWriter((request, response) -> {
                    boolean preview = cvPreview.matches(request)
                            || applicantCvPreview.matches(request)
                            || chatPreview.matches(request)
                            || ("GET".equals(request.getMethod())
                                    && "true".equals(request.getParameter("preview"))
                                    && "application/pdf".equals(response.getContentType())
                                    && response.getHeader("Content-Disposition") != null
                                    && response.getHeader("Content-Disposition").startsWith("inline;"));
                    response.setHeader("X-Frame-Options", preview ? "SAMEORIGIN" : "DENY");
                    response.setHeader(
                            "Content-Security-Policy",
                            preview
                                    ? "script-src 'none'; base-uri 'none'; frame-ancestors 'self'; form-action 'none'"
                                    : "default-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'self'");
                }))
                .csrf(c -> c.csrfTokenRepository(csrf).csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .authorizeHttpRequests(c -> c.dispatcherTypeMatchers(DispatcherType.ASYNC, DispatcherType.ERROR)
                        .permitAll()
                        .requestMatchers("/api/v1/auth/csrf", "/api/v1/auth/login")
                        .permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/v1/error-reports")
                        .permitAll()
                        .requestMatchers(
                                org.springframework.http.HttpMethod.GET,
                                "/api/v1/topics",
                                "/api/v1/topics/{id}",
                                "/api/v1/periods",
                                "/api/v1/periods/current")
                        .permitAll()
                        .requestMatchers("/api/**")
                        .authenticated()
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/css/**",
                                "/js/**",
                                "/images/uet.webp",
                                "/actuator/health",
                                "/favicon.ico")
                        .permitAll()
                        .anyRequest()
                        .denyAll())
                .exceptionHandling(c -> c.authenticationEntryPoint((req, res, failure) -> {
                            recorder.record(req, "UNAUTHENTICATED_ACCESS", "Authentication required");
                            error(res, 401, "Vui lòng đăng nhập.");
                        })
                        .accessDeniedHandler((req, res, failure) -> {
                            recorder.record(req, "ACCESS_DENIED", "Access denied");
                            error(res, 403, "Bạn không có quyền thực hiện thao tác này hoặc phiên yêu cầu đã hết hạn.");
                        }))
                .addFilterBefore(new OpaqueSessionAuthFilter(sessions), AnonymousAuthenticationFilter.class)
                .build();
    }

    private static void error(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
    }
}
