package com.vulnfollowup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vulnfollowup.security.AuthenticatedUser;
import com.vulnfollowup.security.TokenVerifier;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityRbacTests {

  @Autowired private MockMvc mockMvc;
  @Autowired private CorsConfigurationSource corsConfigurationSource;

  @MockitoBean private TokenVerifier tokenVerifier;

  @Test
  void healthEndpointIsPublic() throws Exception {
    mockMvc
        .perform(get("/api/health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"));
  }

  @Test
  void androidWebViewOriginIsAllowedByCors() throws Exception {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setRequestURI("/api/auth/login");
    CorsConfiguration cors = corsConfigurationSource.getCorsConfiguration(request);
    assertThat(cors).isNotNull();
    assertThat(cors.getAllowedOrigins()).contains("https://localhost");

    mockMvc
        .perform(
            options("/api/auth/login")
                .header(HttpHeaders.ORIGIN, "https://localhost")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "content-type"))
        .andExpect(status().isOk())
        .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "https://localhost"));
  }

  @Test
  void authMeReturns401WithoutToken() throws Exception {
    mockMvc
        .perform(get("/api/auth/me"))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.error").value("NO_AUTENTICADO"));
  }

  @Test
  void authMeReturnsUserWithValidBearerToken() throws Exception {
    UUID adminId = UUID.fromString("11111111-1111-1111-1111-111111111111");
    when(tokenVerifier.verify("token-admin"))
        .thenReturn(
            Optional.of(
                new AuthenticatedUser(
                    adminId, "admin@vulnfollowup.local", "Admin VulnFollowUp", "ADMIN")));

    mockMvc
        .perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer token-admin"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.autenticado").value(true))
        .andExpect(jsonPath("$.usuario.rol").value("ADMIN"));
  }

  @Test
  void viewerCannotCreateAssetOrProvider() throws Exception {
    UUID viewerId = UUID.fromString("33333333-3333-3333-3333-333333333333");
    when(tokenVerifier.verify("token-viewer"))
        .thenReturn(
            Optional.of(
                new AuthenticatedUser(
                    viewerId, "viewer@vulnfollowup.local", "Viewer Cliente", "VIEWER")));

    mockMvc
        .perform(
            post("/api/assets")
                .header(HttpHeaders.AUTHORIZATION, "Bearer token-viewer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error").value("PROHIBIDO"));

    mockMvc
        .perform(
            post("/api/providers")
                .header(HttpHeaders.AUTHORIZATION, "Bearer token-viewer")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error").value("PROHIBIDO"));
  }

  @Test
  void analystCannotCreateProviderOnlyAdminCan() throws Exception {
    UUID analystId = UUID.fromString("22222222-2222-2222-2222-222222222222");
    when(tokenVerifier.verify("token-analyst"))
        .thenReturn(
            Optional.of(
                new AuthenticatedUser(
                    analystId, "analyst@vulnfollowup.local", "Analyst VulnFollowUp", "ANALYST")));

    mockMvc
        .perform(
            post("/api/providers")
                .header(HttpHeaders.AUTHORIZATION, "Bearer token-analyst")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error").value("PROHIBIDO"));
  }
}
