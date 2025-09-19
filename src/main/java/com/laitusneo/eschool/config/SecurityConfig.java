package com.laitusneo.eschool.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/school-admin/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/validate-token").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/logout").permitAll()
                        .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .requestMatchers("/test").permitAll()

                        // Swagger/OpenAPI Documentation endpoints
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**",
                                "/api-docs/**",
                                "/swagger-config"
                        ).permitAll()

                        // Platform Admin only endpoints
                        .requestMatchers("/api/admin/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN")

                        // School management endpoints - Platform Admins only
                        .requestMatchers(HttpMethod.GET, "/api/schools/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/schools/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/schools/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/schools/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/schools/**").hasRole("SUPER_ADMIN")

                        // School Admin management endpoints - Super Admin only
                        .requestMatchers(HttpMethod.POST, "/api/school-admins").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/school-admins/**").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/school-admins/**").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/school-admins/*/status").hasRole("SUPER_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/school-admins").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/school-admins/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN")

                        // School Admin accessible endpoints - they can access their own school's data
                        .requestMatchers(HttpMethod.GET, "/api/school-admins/school/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN", "SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/dashboard/school-admin/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN", "SCHOOL_ADMIN")

                        // Future school-specific endpoints that school admins can access
                        .requestMatchers(HttpMethod.GET, "/api/school/profile").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN", "SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/school/profile").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN", "SCHOOL_ADMIN")
                        .requestMatchers("/api/school/students/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN", "SCHOOL_ADMIN")
                        .requestMatchers("/api/school/teachers/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN", "SCHOOL_ADMIN")
                        .requestMatchers("/api/school/classes/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN", "SCHOOL_ADMIN")

                        // Academics module endpoints - restricted to School Admin only
                        .requestMatchers("/api/academics/**").hasRole("SCHOOL_ADMIN")

                        // Calendar module endpoints - School Admin can create/modify, all authenticated users can view
                        .requestMatchers(HttpMethod.POST, "/api/calendar/events").hasRole("SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/calendar/events/**").hasRole("SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/calendar/events/**").hasRole("SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/calendar/events/**").hasRole("SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/calendar/reports/**").hasRole("SCHOOL_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/calendar/**").hasAnyRole("SUPER_ADMIN", "PLATFORM_ADMIN", "SCHOOL_ADMIN", "TEACHER", "STUDENT")

                        // All other requests require authentication
                        .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .headers(headers -> {
                    headers.frameOptions().disable();
                }) // For H2 console
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(
                "https://g04d53h2-8081.inc1.devtunnels.ms",
                "http://localhost:3000",
                "http://localhost:5173",
                "http://localhost:4200",
                "http://localhost:8080",
                "http://localhost:3001",
                "https://4c1b55fc5d46.ngrok-free.app"
                // Added for potential school admin frontend
        ));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(false);
        configuration.setMaxAge(3600L); // Cache preflight response for 1 hour

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}