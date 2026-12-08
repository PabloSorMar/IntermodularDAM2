package com.vulnfollowup.controller;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);
  private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
      new ParameterizedTypeReference<>() {};
  private static final ParameterizedTypeReference<List<Map<String, Object>>> LIST_OF_MAPS_TYPE =
      new ParameterizedTypeReference<>() {};

  private final String supabaseUrl;
  private final String supabaseKey;
  private final RestClient restClient;

  public AuthController(
      @Value("${app.supabase.url:}") String supabaseUrl,
      @Value("${app.supabase.publishable-key:}") String supabaseKey) {
    this.supabaseUrl = supabaseUrl.replaceAll("/+$", "");
    this.supabaseKey = supabaseKey;
    this.restClient = RestClient.create();
  }

  @PostMapping("/login")
  public ResponseEntity<Map<String, Object>> login(@RequestBody(required = false) LoginRequest req) {
    if (supabaseUrl.isBlank() || supabaseKey.isBlank()) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of(
              "autenticado", false,
              "mensaje", "Falta configurar SUPABASE_URL o SUPABASE_PUBLISHABLE_KEY en .env."));
    }

    if (req == null || isBlank(req.email()) || isBlank(req.password())) {
      return ResponseEntity.badRequest()
          .body(Map.of(
              "autenticado", false,
              "mensaje", "Debes introducir email y contraseña."));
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
            .body(Map.of(
                "autenticado", false,
                "mensaje", "No se ha podido iniciar sesión: respuesta inválida."));
      }

      String accessToken = String.valueOf(authBody.get("access_token"));
      String userId = "";
      String userEmail = email;

      Object userObj = authBody.get("user");
      if (userObj instanceof Map<?, ?> userMap) {
        if (userMap.get("id") != null) {
          userId = String.valueOf(userMap.get("id"));
        }
        if (userMap.get("email") != null) {
          userEmail = String.valueOf(userMap.get("email"));
        }
      }

      ProfileInfo profile = fetchProfile(accessToken, userId, userEmail);
      LOGGER.info("Login correcto: {} [{}]", userEmail, profile.rol());

      Map<String, Object> usuario = new LinkedHashMap<>();
      usuario.put("id", userId);
      usuario.put("email", userEmail);
      usuario.put("nombre_completo", profile.nombreCompleto());
      usuario.put("rol", profile.rol());

      Map<String, Object> response = new LinkedHashMap<>();
      response.put("autenticado", true);
      response.put("token", accessToken);
      response.put("usuario", usuario);
      response.put(
          "mensaje",
          "Te has logeado con éxito como " + profile.nombreCompleto() + " (" + profile.rol() + ").");

      return ResponseEntity.ok(response);
    } catch (RestClientResponseException ex) {
      LOGGER.info("Login fallido para usuario: {} (HTTP {})", email, ex.getStatusCode().value());
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of(
              "autenticado", false,
              "mensaje", "No se ha podido iniciar sesión: correo o contraseña incorrectos."));
    } catch (Exception ex) {
      LOGGER.warn("Error contactando con Supabase Auth: {}", ex.getMessage());
      return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
          .body(Map.of(
              "autenticado", false,
              "mensaje", "No se pudo contactar con el servicio de autenticación."));
    }
  }

  private ProfileInfo fetchProfile(String accessToken, String userId, String fallbackEmail) {
    String defaultName =
        fallbackEmail.contains("@")
            ? fallbackEmail.substring(0, fallbackEmail.indexOf('@'))
            : fallbackEmail;

    if (isBlank(userId) || isBlank(accessToken)) {
      return new ProfileInfo(defaultName, "VIEWER");
    }

    try {
      String encodedId = URLEncoder.encode(userId, StandardCharsets.UTF_8);
      List<Map<String, Object>> rows =
          restClient
              .get()
              .uri(supabaseUrl + "/rest/v1/profiles?id=eq." + encodedId + "&select=*")
              .header("apikey", supabaseKey)
              .header("Authorization", "Bearer " + accessToken)
              .retrieve()
              .body(LIST_OF_MAPS_TYPE);

      if (rows == null || rows.isEmpty()) {
        LOGGER.warn("No se encontró fila en public.profiles para userId={}", userId);
        return new ProfileInfo(defaultName, "VIEWER");
      }

      Map<String, Object> row = rows.getFirst();
      String nombre = firstNonBlank(row.get("nombre_completo"), row.get("full_name"), defaultName);
      String rol = firstNonBlank(row.get("rol"), row.get("role"), "VIEWER");
      return new ProfileInfo(nombre, rol);
    } catch (RestClientResponseException ex) {
      LOGGER.warn(
          "Error leyendo public.profiles (HTTP {}): {}",
          ex.getStatusCode().value(),
          ex.getResponseBodyAsString());
    } catch (Exception ex) {
      LOGGER.warn("Error leyendo public.profiles: {}", ex.getMessage());
    }

    return new ProfileInfo(defaultName, "VIEWER");
  }

  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private static String firstNonBlank(Object primary, Object secondary, String fallback) {
    if (primary != null && !String.valueOf(primary).isBlank()) {
      return String.valueOf(primary);
    }
    if (secondary != null && !String.valueOf(secondary).isBlank()) {
      return String.valueOf(secondary);
    }
    return fallback;
  }

  public record LoginRequest(String email, String password) {}

  private record ProfileInfo(String nombreCompleto, String rol) {}
}
