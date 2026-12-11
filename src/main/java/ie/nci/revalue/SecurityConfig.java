package ie.nci.revalue.config;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Build a standard JSON security error response
    private void writeSecurityError(
            HttpServletResponse response,
            HttpStatus status,
            String message) throws IOException {

        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String json = """
                {
                    "status": %d,
                    "error": "%s",
                    "message": "%s",
                    "timestamp": "%s"
                }
                """.formatted(
                status.value(),
                status.getReasonPhrase(),
                message,
                LocalDateTime.now(ZoneOffset.UTC)
        );

        response.getWriter().write(json);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                // Enable CSRF protection
                .csrf(Customizer.withDefaults())

                // Configure session-based authentication
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )

                // Persist authentication in the HTTP session
                .securityContext(context -> context
                        .securityContextRepository(
                                new HttpSessionSecurityContextRepository()
                        )
                        .requireExplicitSave(true)
                )

                // Configure access permissions
                .authorizeHttpRequests(auth -> auth

                        // Public website pages and assets
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/about.html",
                                "/how-it-works.html",
                                "/rewards.html",
                                "/login.html",
                                "/register.html",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico",
                                "/error"
                        ).permitAll()

                        // Public CSRF endpoint
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/csrf"
                        ).permitAll()

                        // Public authentication endpoints
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login"
                        ).permitAll()

                        // Administrator pages and endpoints
                        .requestMatchers(
                                "/admin-profile.html",
                                "/api/admin/**"
                        ).hasRole("ADMIN")

                        // Protected user dashboard
                        .requestMatchers(
                                "/dashboard.html"
                        ).authenticated()

                        // All remaining endpoints
                        .anyRequest().authenticated()
                )

                // Configure logout
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler(
                                (request, response, authentication) ->
                                        response.setStatus(
                                                HttpServletResponse.SC_NO_CONTENT
                                        )
                        )
                )

                // Configure standard JSON security errors
                .exceptionHandling(exception -> exception

                        // HTTP 401 - Authentication required
                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        writeSecurityError(
                                                response,
                                                HttpStatus.UNAUTHORIZED,
                                                "Authentication is required."
                                        )
                        )

                        // HTTP 403 - Access denied or invalid CSRF
                        .accessDeniedHandler(
                                (request, response, accessDeniedException) ->
                                        writeSecurityError(
                                                response,
                                                HttpStatus.FORBIDDEN,
                                                "Access denied."
                                        )
                        )
                )

                // Disable default authentication interfaces
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable());

        return http.build();
    }
}
