package com.vulnfollowup.security;

import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  private final BearerTokenAuthFilter bearerTokenAuthFilter;
  private final List<String> allowedOrigins;

  public SecurityConfig(
      BearerTokenAuthFilter bearerTokenAuthFilter,
      @Value("${app.cors.allowed-origins:http://localhost:4200,http://localhost:8100,capacitor://localhost}")
          String origins) {
    this.bearerTokenAuthFilter = bearerTokenAuthFilter;
    this.allowedOrigins =
        Arrays.stream(origins.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        .csrf(AbstractHttpConfigurer::disable)
        .cors(Customizer.withDefaults())
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .exceptionHandling(
            ex ->
                ex.authenticationEntryPoint(
                        (req, res, authEx) -> {
                          res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                          res.setCharacterEncoding(StandardCharsets.UTF_8.name());
                          res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                          res.getWriter()
                              .write(
                                  "{\"error\":\"NO_AUTENTICADO\",\"mensaje\":\"Se requiere un token Bearer válido para acceder a este recurso.\"}");
                        })
                    .accessDeniedHandler(
                        (req, res, accessEx) -> {
                          res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                          res.setCharacterEncoding(StandardCharsets.UTF_8.name());
                          res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                          res.getWriter()
                              .write(
                                  "{\"error\":\"PROHIBIDO\",\"mensaje\":\"Tu rol no tiene permisos para realizar esta operación.\"}");
                        }))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(HttpMethod.OPTIONS, "/**")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/health")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/api/auth/login")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/auth/me")
                    .authenticated()
                    // Lectura permitida a los 3 roles autenticados
                    .requestMatchers(
                        HttpMethod.GET,
                        "/api/assets/**",
                        "/api/vulnerabilities/**",
                        "/api/dashboard/**",
                        "/api/providers/**")
                    .hasAnyRole("ADMIN", "ANALYST", "VIEWER")
                    // Gestión de activos y vulnerabilidades: ADMIN y ANALYST
                    .requestMatchers(HttpMethod.POST, "/api/assets/**", "/api/vulnerabilities/**")
                    .hasAnyRole("ADMIN", "ANALYST")
                    .requestMatchers(HttpMethod.PUT, "/api/assets/**", "/api/vulnerabilities/**")
                    .hasAnyRole("ADMIN", "ANALYST")
                    .requestMatchers(HttpMethod.PATCH, "/api/assets/**", "/api/vulnerabilities/**")
                    .hasAnyRole("ADMIN", "ANALYST")
                    // Proveedores TIC (SGE) y borrados: solo ADMIN
                    .requestMatchers(HttpMethod.POST, "/api/providers/**")
                    .hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PUT, "/api/providers/**")
                    .hasRole("ADMIN")
                    .requestMatchers(HttpMethod.PATCH, "/api/providers/**")
                    .hasRole("ADMIN")
                    .requestMatchers(HttpMethod.DELETE, "/api/**")
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated())
        .addFilterBefore(bearerTokenAuthFilter, UsernamePasswordAuthenticationFilter.class)
        .build();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(allowedOrigins);
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("Content-Type", "Authorization"));
    config.setAllowCredentials(false);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/api/**", config);
    return source;
  }
}
