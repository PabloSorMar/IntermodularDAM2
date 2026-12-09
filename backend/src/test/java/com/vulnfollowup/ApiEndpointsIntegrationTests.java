package com.vulnfollowup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.vulnfollowup.security.AuthenticatedUser;
import com.vulnfollowup.security.TokenVerifier;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiEndpointsIntegrationTests {

  private static final UUID ADMIN_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
  private static final UUID ANALYST_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
  private static final UUID VIEWER_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");
  private static final String ASSET_API_PAGOS = "bbbb1111-1111-1111-1111-111111111111";
  private static final String PROVIDER_HOSTINGSUR = "aaaa1111-1111-1111-1111-111111111111";
  private static final String PROVIDER_CLOUDFIN = "aaaa2222-2222-2222-2222-222222222222";

  @Autowired private MockMvc mockMvc;

  @MockitoBean private TokenVerifier tokenVerifier;

  @BeforeEach
  void setupTokens() {
    when(tokenVerifier.verify("tok-admin"))
        .thenReturn(
            Optional.of(
                new AuthenticatedUser(
                    ADMIN_ID, "admin@vulnfollowup.local", "Admin VulnFollowUp", "ADMIN")));
    when(tokenVerifier.verify("tok-analyst"))
        .thenReturn(
            Optional.of(
                new AuthenticatedUser(
                    ANALYST_ID, "analyst@vulnfollowup.local", "Analyst VulnFollowUp", "ANALYST")));
    when(tokenVerifier.verify("tok-viewer"))
        .thenReturn(
            Optional.of(
                new AuthenticatedUser(
                    VIEWER_ID, "viewer@vulnfollowup.local", "Viewer Cliente", "VIEWER")));
  }

  @Test
  void cu2AssetLifecycleAndViewerReadOnly() throws Exception {
    String payload =
        """
        {
          "nombre": "Pasarela SEPA",
          "tipo": "Microservicio",
          "responsable": "Equipo Transferencias",
          "entorno": "PRODUCCION",
          "proveedor_id": "%s"
        }
        """
            .formatted(PROVIDER_HOSTINGSUR);

    MvcResult created =
        mockMvc
            .perform(
                post("/api/assets")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer tok-analyst")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(payload))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nombre").value("Pasarela SEPA"))
            .andExpect(jsonPath("$.estado").value("ACTIVO"))
            .andReturn();

    String body = created.getResponse().getContentAsString();
    String id = extractJsonField(body, "id");

    mockMvc
        .perform(
            patch("/api/assets/" + id + "/status")
                .header(HttpHeaders.AUTHORIZATION, "Bearer tok-analyst")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"estado\":\"INACTIVO\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.estado").value("INACTIVO"));

    mockMvc
        .perform(
            get("/api/assets")
                .param("estado", "INACTIVO")
                .header(HttpHeaders.AUTHORIZATION, "Bearer tok-viewer"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[?(@.nombre == 'Pasarela SEPA')]").isNotEmpty());
  }

  @Test
  void cu3Cu4Cu5VulnerabilityFlowOptimisticLockAssessmentAndProviderReport() throws Exception {
    // 1. Rechaza CVSS incoherente (versión 4.0 con vector 3.1)
    String invalidCvss =
        """
        {
          "identificador": "VFU-BAD-001",
          "titulo": "Incoherente",
          "descripcion": "Debe rechazarse",
          "version_cvss": "4.0",
          "vector_cvss": "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H",
          "puntuacion_base": 9.8,
          "severidad": "CRITICA",
          "activos_ids": ["%s"]
        }
        """
            .formatted(ASSET_API_PAGOS);

    mockMvc
        .perform(
            post("/api/vulnerabilities")
                .header(HttpHeaders.AUTHORIZATION, "Bearer tok-analyst")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidCvss))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("CVSS_INVALIDO"));

    // 2. Alta válida (CU3)
    String validVuln =
        """
        {
          "identificador": "CVE-2026-99999",
          "titulo": "Vulnerabilidad crítica en API de pagos",
          "descripcion": "Prueba integral de ciclo completo.",
          "referencias": "https://nvd.nist.gov",
          "version_cvss": "3.1",
          "vector_cvss": "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H",
          "puntuacion_base": 9.8,
          "severidad": "CRITICA",
          "activos_ids": ["%s"],
          "fecha_objetivo": "2026-12-31"
        }
        """
            .formatted(ASSET_API_PAGOS);

    MvcResult created =
        mockMvc
            .perform(
                post("/api/vulnerabilities")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer tok-analyst")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(validVuln))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.identificador").value("CVE-2026-99999"))
            .andExpect(jsonPath("$.estado").value("ABIERTA"))
            .andExpect(jsonPath("$.severidad").value("CRITICA"))
            .andExpect(jsonPath("$.valoraciones.length()").value(1))
            .andReturn();

    String vulnJson = created.getResponse().getContentAsString();
    String vulnId = extractJsonField(vulnJson, "id");
    String versionActual = extractJsonNumber(vulnJson, "version");

    // 3. Cambio de estado con versión correcta (CU4)
    String updateStatus =
        """
        {
          "estado": "PENDIENTE_REMEDIACION",
          "responsable_id": "%s",
          "comentario": "Parche planificado en ventana de mantenimiento",
          "evidencia": "Ticket JIRA-1042",
          "version_esperada": %s
        }
        """
            .formatted(ANALYST_ID, versionActual);

    mockMvc
        .perform(
            patch("/api/vulnerabilities/" + vulnId + "/status")
                .header(HttpHeaders.AUTHORIZATION, "Bearer tok-analyst")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateStatus))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.estado").value("PENDIENTE_REMEDIACION"))
        .andExpect(jsonPath("$.historial_remediacion.length()").value(1));

    // 4. Conflicto optimista (409) al enviar de nuevo la versión antigua
    mockMvc
        .perform(
            patch("/api/vulnerabilities/" + vulnId + "/status")
                .header(HttpHeaders.AUTHORIZATION, "Bearer tok-analyst")
                .contentType(MediaType.APPLICATION_JSON)
                .content(updateStatus))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error").value("CONFLICTO_CONCURRENCIA"));

    // 5. Nueva valoración CVSS 4.0 (POST /assessment)
    String assessment40 =
        """
        {
          "version_cvss": "4.0",
          "vector_cvss": "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:H/SC:N/SI:N/SA:N",
          "puntuacion_base": 9.3,
          "severidad": "CRITICA"
        }
        """;

    mockMvc
        .perform(
            post("/api/vulnerabilities/" + vulnId + "/assessment")
                .header(HttpHeaders.AUTHORIZATION, "Bearer tok-analyst")
                .contentType(MediaType.APPLICATION_JSON)
                .content(assessment40))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.version_cvss").value("4.0"))
        .andExpect(jsonPath("$.puntuacion_base").value(9.3))
        .andExpect(jsonPath("$.valoraciones.length()").value(2));

    // 6. Consulta filtrada y paginada por VIEWER (CU5)
    mockMvc
        .perform(
            get("/api/vulnerabilities")
                .param("severidad", "CRITICA")
                .param("estado", "PENDIENTE_REMEDIACION")
                .param("minScore", "9.0")
                .param("page", "0")
                .param("size", "10")
                .header(HttpHeaders.AUTHORIZATION, "Bearer tok-viewer"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.total_elementos").value(1))
        .andExpect(jsonPath("$.contenido[0].identificador").value("CVE-2026-99999"));

    // 7. Dashboard summary vía JDBC
    mockMvc
        .perform(
            get("/api/dashboard/summary").header(HttpHeaders.AUTHORIZATION, "Bearer tok-viewer"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.criticas_abiertas").value(1))
        .andExpect(jsonPath("$.total_activos").value(8))
        .andExpect(jsonPath("$.total_proveedores").value(5));

    // 8. Informe por proveedor SGE (regla "en riesgo")
    mockMvc
        .perform(
            get("/api/providers/" + PROVIDER_HOSTINGSUR + "/report")
                .header(HttpHeaders.AUTHORIZATION, "Bearer tok-viewer"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.proveedor.en_riesgo").value(true))
        .andExpect(jsonPath("$.total_criticas_pendientes").value(1))
        .andExpect(jsonPath("$.vulnerabilidades_pendientes[0].identificador").value("CVE-2026-99999"));

    // CloudFin Ibérica S.A. tiene fecha_revision 2026-10-01 (vencida) -> en_riesgo = true
    mockMvc
        .perform(
            get("/api/providers/" + PROVIDER_CLOUDFIN + "/report")
                .header(HttpHeaders.AUTHORIZATION, "Bearer tok-viewer"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.proveedor.en_riesgo").value(true));
  }

  private static String extractJsonField(String json, String field) {
    String needle = "\"" + field + "\":\"";
    int start = json.indexOf(needle);
    assertThat(start).isGreaterThanOrEqualTo(0);
    int valStart = start + needle.length();
    int end = json.indexOf('"', valStart);
    return json.substring(valStart, end);
  }

  private static String extractJsonNumber(String json, String field) {
    String needle = "\"" + field + "\":";
    int start = json.indexOf(needle);
    assertThat(start).isGreaterThanOrEqualTo(0);
    int valStart = start + needle.length();
    int end = valStart;
    while (end < json.length() && Character.isDigit(json.charAt(end))) {
      end++;
    }
    return json.substring(valStart, end);
  }
}
