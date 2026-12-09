package com.vulnfollowup.security;

import com.vulnfollowup.entity.ProfileEntity;
import com.vulnfollowup.repository.ProfileRepository;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * Verifica el JWT contra Supabase Auth (/auth/v1/user) y resuelve el rol real
 * del usuario en public.profiles (nunca confía en permisos enviados por el cliente).
 */
@Component
public class SupabaseTokenVerifier implements TokenVerifier {

  private static final Logger LOGGER = LoggerFactory.getLogger(SupabaseTokenVerifier.class);
  private static final long CACHE_TTL_SECONDS = 60;
  private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE =
      new ParameterizedTypeReference<>() {};

  private final String supabaseUrl;
  private final String supabaseKey;
  private final ProfileRepository profileRepository;
  private final RestClient restClient;
  private final Map<String, CachedAuth> tokenCache = new ConcurrentHashMap<>();

  public SupabaseTokenVerifier(
      @Value("${app.supabase.url:}") String supabaseUrl,
      @Value("${app.supabase.publishable-key:}") String supabaseKey,
      ProfileRepository profileRepository) {
    this.supabaseUrl = supabaseUrl.replaceAll("/+$", "");
    this.supabaseKey = supabaseKey;
    this.profileRepository = profileRepository;
    this.restClient = RestClient.create();
  }

  @Override
  public Optional<AuthenticatedUser> verify(String bearerToken) {
    if (bearerToken == null || bearerToken.isBlank() || supabaseUrl.isBlank() || supabaseKey.isBlank()) {
      return Optional.empty();
    }

    Instant now = Instant.now();
    CachedAuth cached = tokenCache.get(bearerToken);
    if (cached != null && cached.expiresAt().isAfter(now)) {
      return resolveFromProfile(cached.userId(), cached.email());
    }
    if (cached != null) {
      tokenCache.remove(bearerToken);
    }

    try {
      Map<String, Object> userBody =
          restClient
              .get()
              .uri(supabaseUrl + "/auth/v1/user")
              .header("apikey", supabaseKey)
              .header("Authorization", "Bearer " + bearerToken)
              .retrieve()
              .body(MAP_TYPE);

      if (userBody == null || userBody.get("id") == null) {
        return Optional.empty();
      }

      UUID userId = UUID.fromString(String.valueOf(userBody.get("id")));
      String email = userBody.get("email") != null ? String.valueOf(userBody.get("email")) : "";

      if (tokenCache.size() > 500) {
        tokenCache.clear();
      }
      tokenCache.put(bearerToken, new CachedAuth(userId, email, now.plusSeconds(CACHE_TTL_SECONDS)));

      return resolveFromProfile(userId, email);
    } catch (RestClientResponseException ex) {
      LOGGER.debug("Token rechazado por Supabase Auth (HTTP {})", ex.getStatusCode().value());
      return Optional.empty();
    } catch (Exception ex) {
      LOGGER.warn("Error verificando token Bearer: {}", ex.getMessage());
      return Optional.empty();
    }
  }

  private Optional<AuthenticatedUser> resolveFromProfile(UUID userId, String fallbackEmail) {
    Optional<ProfileEntity> profileOpt = profileRepository.findById(userId);
    if (profileOpt.isPresent()) {
      ProfileEntity profile = profileOpt.get();
      if (!profile.isActivo()) {
        LOGGER.info("Acceso denegado a usuario desactivado: {}", profile.getEmail());
        return Optional.empty();
      }
      String email =
          (profile.getEmail() != null && !profile.getEmail().isBlank())
              ? profile.getEmail()
              : fallbackEmail;
      String nombre =
          (profile.getNombreCompleto() != null && !profile.getNombreCompleto().isBlank())
              ? profile.getNombreCompleto()
              : defaultName(email);
      String rol =
          (profile.getRol() != null && !profile.getRol().isBlank()) ? profile.getRol() : "VIEWER";
      return Optional.of(new AuthenticatedUser(userId, email, nombre, rol));
    }

    // Si el perfil aún no existe en BD, se aplica principio de mínimo privilegio (VIEWER)
    return Optional.of(new AuthenticatedUser(userId, fallbackEmail, defaultName(fallbackEmail), "VIEWER"));
  }

  private static String defaultName(String email) {
    if (email == null || email.isBlank()) {
      return "Usuario";
    }
    return email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
  }

  private record CachedAuth(UUID userId, String email, Instant expiresAt) {}
}
