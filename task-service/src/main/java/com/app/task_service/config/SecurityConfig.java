package com.app.task_service.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.app.task_service.exception.ErrorCode;
import com.app.task_service.exception.ErrorResponse;
import org.springframework.http.HttpStatus;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@Slf4j
public class SecurityConfig {

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_PROJECT_MANAGER = "PROJECT_MANAGER";
    private static final String ROLE_TEAM_LEADER = "TEAM_LEADER";
    private static final String ROLE_TEAM_MEMBER = "TEAM_MEMBER";

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        log.info("Configuring security rules for Task Service");
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/actuator/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()

                        // Task yönetimi endpointleri - admin ve project manager
                        .requestMatchers(HttpMethod.POST, "/api/v1/tasks")
                        .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER)

                        // Task güncelleme endpointleri
                        .requestMatchers(HttpMethod.PUT, "/api/v1/tasks/{id}")
                        .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER, ROLE_TEAM_LEADER)

                        // Task silme endpointi - sadece admin ve project manager
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/tasks/{id}")
                        .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER)

                        // Task durumu güncelleme endpointi - tüm roller
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/tasks/{taskId}/status")
                        .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER, ROLE_TEAM_LEADER, ROLE_TEAM_MEMBER)

                        // Proje görevlerinden atanan kişiyi kaldırma endpointi
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/tasks/project/{projectId}/remove-assignee/{assigneeId}")
                        .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER)

                        // Sprint bazlı task listeleme endpointi - tüm roller okuyabilir
                        .requestMatchers(HttpMethod.GET, "/api/v1/tasks/sprint/{sprintId}")
                        .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER, ROLE_TEAM_LEADER, ROLE_TEAM_MEMBER)

                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                    .accessDeniedHandler((request, response, accessDeniedException) -> {
                        ErrorResponse errorResponse = ErrorResponse.of(
                            ErrorCode.UNAUTHORIZED_ACCESS,
                            HttpStatus.FORBIDDEN.value(),
                            request.getRequestURI()
                        );
                        response.setContentType("application/json");
                        response.setStatus(HttpStatus.FORBIDDEN.value());
                        response.getWriter().write(new ObjectMapper().writeValueAsString(errorResponse));
                    })
                )
                .build();
    }
}