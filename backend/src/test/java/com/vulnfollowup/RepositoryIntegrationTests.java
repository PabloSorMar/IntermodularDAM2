package com.vulnfollowup;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.vulnfollowup.entity.AssetEntity;
import com.vulnfollowup.entity.AuditLogEntity;
import com.vulnfollowup.entity.ProfileEntity;
import com.vulnfollowup.entity.RemediationEventEntity;
import com.vulnfollowup.entity.VulnerabilityAssessmentEntity;
import com.vulnfollowup.entity.VulnerabilityEntity;
import com.vulnfollowup.repository.AssetRepository;
import com.vulnfollowup.repository.AuditLogRepository;
import com.vulnfollowup.repository.ProfileRepository;
import com.vulnfollowup.repository.ProviderRepository;
import com.vulnfollowup.repository.RemediationEventRepository;
import com.vulnfollowup.repository.VulnerabilityAssessmentRepository;
import com.vulnfollowup.repository.VulnerabilityRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class RepositoryIntegrationTests {

  @Autowired private ProfileRepository profileRepository;
  @Autowired private ProviderRepository providerRepository;
  @Autowired private AssetRepository assetRepository;
  @Autowired private VulnerabilityRepository vulnerabilityRepository;
  @Autowired private VulnerabilityAssessmentRepository assessmentRepository;
  @Autowired private RemediationEventRepository remediationEventRepository;
  @Autowired private AuditLogRepository auditLogRepository;

  @Test
  void dataSqlSeedsInitialProfilesProvidersAndAssets() {
    assertThat(profileRepository.findAll()).hasSizeGreaterThanOrEqualTo(3);
    assertThat(providerRepository.findAllByOrderByNombreAsc()).hasSizeGreaterThanOrEqualTo(5);
    assertThat(assetRepository.findAllByOrderByNombreAsc()).hasSizeGreaterThanOrEqualTo(8);
  }

  @Test
  void savesVulnerabilityWithManyToManyAssetsAssessmentsEventsAndAuditLog() {
    ProfileEntity analyst =
        profileRepository.findByEmailIgnoreCase("analyst@vulnfollowup.local").orElseThrow();
    AssetEntity apiPagos = assetRepository.findByNombreIgnoreCase("API de pagos").orElseThrow();
    AssetEntity core =
        assetRepository.findByNombreIgnoreCase("Servidor de aplicaciones Core").orElseThrow();

    VulnerabilityEntity vuln = new VulnerabilityEntity();
    vuln.setIdentificador("CVE-2022-22965-TEST");
    vuln.setTitulo("Spring4Shell prueba integración");
    vuln.setDescripcion("Prueba de persistencia N:M y relaciones completas.");
    vuln.setEstado("ABIERTA");
    vuln.setVersionCvss("3.1");
    vuln.setVectorCvss("CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H");
    vuln.setPuntuacionBase(new BigDecimal("9.8"));
    vuln.setSeveridad("CRITICA");
    vuln.setResponsable(analyst);
    vuln.setFechaObjetivo(LocalDate.of(2026, 12, 31));
    vuln.setActivos(Set.of(apiPagos, core));

    VulnerabilityEntity saved = vulnerabilityRepository.saveAndFlush(vuln);
    assertThat(saved.getId()).isNotNull();
    assertThat(saved.getActivos()).hasSize(2);
    Integer versionInicial = saved.getVersion();
    assertThat(versionInicial).isNotNull();

    saved.setEstado("PENDIENTE_REMEDIACION");
    VulnerabilityEntity updated = vulnerabilityRepository.saveAndFlush(saved);
    assertThat(updated.getVersion()).isGreaterThan(versionInicial);

    VulnerabilityAssessmentEntity assessment = new VulnerabilityAssessmentEntity();
    assessment.setVulnerabilidad(saved);
    assessment.setVersionCvss("3.1");
    assessment.setVectorCvss(saved.getVectorCvss());
    assessment.setPuntuacionBase(saved.getPuntuacionBase());
    assessment.setSeveridad(saved.getSeveridad());
    assessment.setEvaluadoPor(analyst);
    assessmentRepository.saveAndFlush(assessment);
    assertThat(assessmentRepository.findByVulnerabilidadIdOrderByFechaValoracionDesc(saved.getId()))
        .hasSize(1);

    RemediationEventEntity event = new RemediationEventEntity();
    event.setVulnerabilidad(saved);
    event.setAutor(analyst);
    event.setEstadoAnterior("ABIERTA");
    event.setEstadoNuevo("PENDIENTE_REMEDIACION");
    event.setComentario("Asignado parche Spring Framework");
    event.setEvidencia("PR-402");
    remediationEventRepository.saveAndFlush(event);
    assertThat(remediationEventRepository.findByVulnerabilidadIdOrderByFechaCreacionDesc(saved.getId()))
        .hasSize(1);

    AuditLogEntity audit = new AuditLogEntity();
    audit.setUsuario(analyst);
    audit.setAccion("CREAR_VULNERABILIDAD");
    audit.setTipoEntidad("VULNERABILITY");
    audit.setEntidadId(saved.getId().toString());
    audit.setDetalle(Map.of("identificador", saved.getIdentificador()));
    auditLogRepository.saveAndFlush(audit);
    assertThat(auditLogRepository.findTop50ByOrderByFechaCreacionDesc()).isNotEmpty();
  }

  @Test
  void databaseCheckConstraintRejectsIncoherentCvss() {
    VulnerabilityEntity invalid = new VulnerabilityEntity();
    invalid.setIdentificador("VFU-INVALID-CHECK");
    invalid.setTitulo("CVSS incoherente");
    invalid.setDescripcion("Versión 4.0 con vector 3.1");
    invalid.setEstado("ABIERTA");
    invalid.setVersionCvss("4.0");
    invalid.setVectorCvss("CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:U/C:H/I:H/A:H");
    invalid.setPuntuacionBase(new BigDecimal("9.8"));
    invalid.setSeveridad("CRITICA");

    assertThatThrownBy(() -> vulnerabilityRepository.saveAndFlush(invalid))
        .isInstanceOf(DataIntegrityViolationException.class);
  }
}
