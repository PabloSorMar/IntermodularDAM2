package com.vulnfollowup.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.vulnfollowup.entity.ProfileEntity;
import com.vulnfollowup.repository.ProfileRepository;
import com.vulnfollowup.security.AuthenticatedUser;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);
  private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
      new ParameterizedTypeReference<>() {};

  private final String supabaseUrl;
  private final String supabaseKey;
  private final ProfileRepository profileRepository;
  private final RestClient restClient = RestClient.create();

  public AuthController(
      @Value("${app.supabase.url:}") String supabaseUrl,
      @Value("${app.supabase.publishable-key:}") String supabaseKey,
      ProfileRepository profileRepository) {
    this.supabaseUrl = supabaseUrl.replaceAll("/+$", "");
    this.supabaseKey = supabaseKey;
    this.profileRepository = profileRepository;
  }

  @GetMapping("/me")
  public ResponseEntity<Map<String, Object>> me(@AuthenticationPrincipal AuthenticatedUser user) {
    if (user == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("autenticado", false, "mensaje", "Sesión no autenticada."));
    }
    return ResponseEntity.ok(
        Map.of(
            "autenticado",
            true,
            "usuario",
            Map.of(
                "id", user.id().toString(),
                "email", user.email(),
                "nombre_completo", user.nombreCompleto(),
                "rol", user.rol())));
  }

  @PostMapping("/login")
  public ResponseEntity<Map<String, Object>> login(@RequestBody(required = false) LoginRequest req) {
    if (req == null || req.email() == null || req.email().isBlank() || req.password() == null || req.password().isBlank()) {
      return ResponseEntity.badRequest()
          .body(Map.of("autenticado", false, "mensaje", "Debes introducir email y contraseña."));
    }

    String email = req.email().trim();
    try {
      Map<String, Object> authBody =
          restClient
              .post()
              .uri(supabaseUrl + "/auth/v1/token?grant_type=password")
              .header("apikey", supabaseKey)
              .contentType(MediaType.APPLICATION_JSON)
              .body(Map.of("email", email, "password", req.password()))
              .retrieve()
              .body(MAP_TYPE);

      if (authBody == null || authBody.get("access_token") == null) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .body(Map.of("autenticado", false, "mensaje", "No se ha podido iniciar sesión."));
      }

      String token = String.valueOf(authBody.get("access_token"));
      Map<?, ?> userMap = authBody.get("user") instanceof Map<?, ?> m ? m : Map.of();
      String userId = userMap.get("id") != null ? String.valueOf(userMap.get("id")) : "";
      String userEmail = userMap.get("email") != null ? String.valueOf(userMap.get("email")) : email;

      ProfileEntity perfil =
          userId.isBlank() ? null : profileRepository.findById(UUID.fromString(userId)).orElse(null);
      String nombre =
          (perfil != null && !perfil.getNombreCompleto().isBlank())
              ? perfil.getNombreCompleto()
              : userEmail.split("@")[0];
      String rol = (perfil != null && !perfil.getRol().isBlank()) ? perfil.getRol() : "VIEWER";

      LOGGER.info("Login correcto: {} [{}]", userEmail, rol);

      Map<String, Object> response = new LinkedHashMap<>();
      response.put("autenticado", true);
      response.put("token", token);
      response.put(
          "usuario",
          Map.of("id", userId, "email", userEmail, "nombre_completo", nombre, "rol", rol));
      response.put("mensaje", "Te has logeado con éxito como " + nombre + " (" + rol + ").");
      return ResponseEntity.ok(response);
    } catch (RestClientResponseException ex) {
      LOGGER.info("Login fallido para {}: HTTP {}", email, ex.getStatusCode().value());
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(
              Map.of(
                  "autenticado",
                  false,
                  "mensaje",
                  "No se ha podido iniciar sesión: correo o contraseña incorrectos."));
    } catch (Exception ex) {
      LOGGER.warn("Error contactando con Supabase Auth: {}", ex.getMessage());
      return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
          .body(Map.of("autenticado", false, "mensaje", "No se pudo contactar con Supabase Auth."));
    }
  }

  public record LoginRequest(String email, String password) {}
}
