package com.app.project_service.config;

import com.app.project_service.security.JwtAuthFilter;
import com.app.project_service.exception.ErrorCode;
import com.app.project_service.exception.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import static com.app.project_service.security.SecurityConstants.*;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
@Slf4j
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;
    private final ObjectMapper objectMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .authorizeHttpRequests(auth -> auth
                // Proje oluşturma - sadece ADMIN ve PROJECT_MANAGER
                .requestMatchers(HttpMethod.POST, "/api/v1/projects/create").hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER)
                
                // Kendi projelerini görüntüleme - tüm kullanıcılar
                .requestMatchers(HttpMethod.GET, "/api/v1/projects/my-projects")
                    .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER, ROLE_TEAM_LEADER, ROLE_TEAM_MEMBER)
                
                // Proje detay görüntüleme - tüm kullanıcılar
                .requestMatchers(HttpMethod.GET, "/api/v1/projects/{id}")
                    .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER, ROLE_TEAM_LEADER, ROLE_TEAM_MEMBER)
                
                // Proje yönetici bilgisi görüntüleme - herkese açık
                .requestMatchers(HttpMethod.GET, "/api/v1/projects/{projectId}/manager-info")
                    .permitAll()
                
                // Proje silme - sadece ADMIN ve PROJECT_MANAGER
                .requestMatchers(HttpMethod.DELETE, "/api/v1/projects/{id}")
                    .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER)
                
                // Üye yönetimi - ADMIN ve PROJECT_MANAGER
                .requestMatchers(HttpMethod.POST, "/api/v1/projects/{projectId}/members")
                    .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER)
                
                // Üye listesi görüntüleme - tüm kullanıcılar
                .requestMatchers(HttpMethod.GET, "/api/v1/projects/{projectId}/members")
                    .hasAnyRole(ROLE_ADMIN, ROLE_PROJECT_MANAGER, ROLE_TEAM_LEADER, ROLE_TEAM_MEMBER)

                // Diğer tüm istekler için authentication gerekli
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
                    response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
                })
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("*")); // Frontend URL'lerini buraya ekleyin
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}