package com.edugrade.config;

import com.edugrade.security.JwtAuthFilter;
import com.edugrade.security.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * SecurityConfig — the central security setup for EduGrade.
 *
 * Key decisions:
 *  - Stateless sessions (JWT-based, no cookies/sessions)
 *  - /api/auth/** is public (login & register)
 *  - Admin-only endpoints protected with ROLE_ADMIN
 *  - Students can access their own data with ROLE_STUDENT
 *  - BCrypt used for password hashing (industry standard)
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity   // enables @PreAuthorize on individual methods
public class SecurityConfig {

    @Autowired private UserDetailsServiceImpl userDetailsService;
    @Autowired private JwtAuthFilter          jwtAuthFilter;

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    // ── Password Encoder ─────────────────────────────

    /**
     * BCryptPasswordEncoder with strength 12.
     * Passwords are NEVER stored in plain text.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    // ── Authentication Provider ───────────────────────

    /**
     * Wires our UserDetailsService and PasswordEncoder together
     * so Spring Security knows how to verify credentials.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    // ── Authentication Manager ────────────────────────

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    // ── Security Filter Chain ─────────────────────────

    /**
     * Defines which endpoints are public and which require authentication.
     *
     * Route permissions summary:
     *   POST /api/auth/**           → public (login, register)
     *   GET  /api/students/**       → ADMIN only
     *   POST /api/students/**       → ADMIN only
     *   PUT  /api/students/**       → ADMIN only
     *   DELETE /api/students/**     → ADMIN only
     *   GET  /api/subjects          → authenticated (both roles)
     *   POST /api/subjects          → ADMIN only
     *   DELETE /api/subjects/**     → ADMIN only
     *   POST /api/marks             → ADMIN only
     *   GET  /api/marks/my          → STUDENT (own marks)
     *   GET  /api/grades/**         → ADMIN (all) / STUDENT (own)
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF (not needed for stateless JWT REST APIs)
            .csrf(csrf -> csrf.disable())

            // Configure CORS using our bean below
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))

            // Stateless — no server-side sessions
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

            // Set up our custom auth provider
            .authenticationProvider(authenticationProvider())

            // URL-based access rules
            .authorizeHttpRequests(auth -> auth

                // ── Public ──────────────────────────
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()

                // ── Admin only ───────────────────────
                .requestMatchers(HttpMethod.POST,   "/api/students/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/students/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/students/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,    "/api/students").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,   "/api/subjects").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/subjects/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,   "/api/marks").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,    "/api/marks").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,    "/api/grades").hasRole("ADMIN")

                // ── Any authenticated user ───────────
                .requestMatchers(HttpMethod.GET, "/api/subjects").authenticated()
                .requestMatchers("/api/marks/my").authenticated()
                .requestMatchers("/api/grades/my").authenticated()
                .requestMatchers("/api/students/me").authenticated()

                // Everything else requires authentication
                .anyRequest().authenticated()
            )

            // Add JWT filter before Spring's default username/password filter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    // ── CORS Configuration ────────────────────────────

    /**
     * Allows the frontend (running on a different port) to call our API.
     * In production, replace "*" with your actual frontend domain.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Parse allowed origins from application.properties
        config.setAllowedOrigins(Arrays.asList(allowedOrigins.split(",")));

        // Allow standard HTTP methods
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // Allow Authorization header (needed for JWT)
        config.setAllowedHeaders(List.of("*"));

        // Allow credentials (cookies, auth headers)
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
