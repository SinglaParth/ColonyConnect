package com.colonyconnect.colonyconnect.config;

import com.colonyconnect.colonyconnect.security.CustomUserDetailsService;
import com.colonyconnect.colonyconnect.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${app.cors.allowed-origins}")
    private String allowedOrigins;

    private final CustomUserDetailsService customUserDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.customUserDetailsService = customUserDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/auth/register", "/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/users", "/users/{id}").hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.POST, "/users").hasRole("SUPER_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/users/{id}").hasRole("SUPER_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/users/{id}").hasRole("SUPER_ADMIN")
                .requestMatchers(HttpMethod.POST, "/communities").hasRole("SUPER_ADMIN")
                .requestMatchers(HttpMethod.GET, "/communities", "/communities/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/communities/{id}").hasRole("SUPER_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/communities/{id}").hasRole("SUPER_ADMIN")
                .requestMatchers(HttpMethod.POST, "/buildings").hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.GET, "/buildings", "/buildings/{id}",
                    "/communities/{communityId}/buildings")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/buildings/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/buildings/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.POST, "/residents")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.GET, "/residents", "/residents/{id}",
                    "/communities/{communityId}/residents", "/buildings/{buildingId}/residents")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/residents/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/residents/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.POST, "/complaints")
                    .hasRole("RESIDENT")
                .requestMatchers(HttpMethod.GET, "/complaints/my")
                    .hasRole("RESIDENT")
                .requestMatchers(HttpMethod.GET, "/complaints", "/complaints/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN", "RESIDENT")
                .requestMatchers(HttpMethod.GET, "/communities/{communityId}/complaints")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.GET, "/buildings/{buildingId}/complaints")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/complaints/{id}/status")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/complaints/{id}")
                    .hasRole("SUPER_ADMIN")
                .requestMatchers(HttpMethod.POST, "/announcements")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.GET, "/announcements/my")
                    .hasAnyRole("RESIDENT", "SECURITY_GUARD")
                .requestMatchers(HttpMethod.GET, "/announcements", "/announcements/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN",
                        "RESIDENT", "SECURITY_GUARD")
                .requestMatchers(HttpMethod.GET, "/communities/{communityId}/announcements")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.GET, "/buildings/{buildingId}/announcements")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.PUT, "/announcements/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/announcements/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.POST, "/visitors")
                    .hasAnyRole("SECURITY_GUARD", "BUILDING_ADMIN", "COMMUNITY_ADMIN", "SUPER_ADMIN")
                .requestMatchers(HttpMethod.GET, "/visitors/my")
                    .hasRole("RESIDENT")
                .requestMatchers(HttpMethod.GET, "/visitors", "/visitors/{id}",
                    "/communities/{communityId}/visitors", "/buildings/{buildingId}/visitors")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN", "SECURITY_GUARD")
                .requestMatchers(HttpMethod.PATCH, "/visitors/{id}/check-in",
                    "/visitors/{id}/check-out", "/visitors/{id}/reject")
                    .hasAnyRole("SECURITY_GUARD", "BUILDING_ADMIN", "COMMUNITY_ADMIN", "SUPER_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/visitors/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.POST, "/maintenance-requests")
                    .hasRole("RESIDENT")
                .requestMatchers(HttpMethod.GET, "/maintenance-requests/my")
                    .hasRole("RESIDENT")
                .requestMatchers(HttpMethod.GET, "/maintenance-requests", "/maintenance-requests/{id}")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN", "RESIDENT")
                .requestMatchers(HttpMethod.GET, "/communities/{communityId}/maintenance-requests")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN")
                .requestMatchers(HttpMethod.GET, "/buildings/{buildingId}/maintenance-requests")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/maintenance-requests/{id}/status")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/maintenance-requests/{id}")
                    .hasRole("RESIDENT")
                .requestMatchers(HttpMethod.PATCH, "/maintenance-requests/{id}/cancel")
                    .hasAnyRole("RESIDENT", "SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/maintenance-requests/{id}")
                    .hasRole("SUPER_ADMIN")
                .requestMatchers(HttpMethod.GET, "/dashboard")
                    .hasAnyRole("SUPER_ADMIN", "COMMUNITY_ADMIN", "BUILDING_ADMIN", "RESIDENT", "SECURITY_GUARD")
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    response.getWriter().write("{\"error\":\"Authentication required\"}");
                })
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpStatus.FORBIDDEN.value());
                    response.setContentType("application/json");
                    response.setCharacterEncoding("UTF-8");
                    response.getWriter().write("{\"error\":\"Access denied\"}");
                })
            )
            .authenticationProvider(authenticationProvider(passwordEncoder()))
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(java.util.Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList());
        configuration.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(java.util.List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
