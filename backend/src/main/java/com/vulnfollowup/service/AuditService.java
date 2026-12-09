package com.vulnfollowup.service;

import com.vulnfollowup.entity.AuditLogEntity;
import com.vulnfollowup.entity.ProfileEntity;
import com.vulnfollowup.repository.AuditLogRepository;
import com.vulnfollowup.repository.ProfileRepository;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

  private final AuditLogRepository auditLogRepository;
  private final ProfileRepository profileRepository;

  public AuditService(AuditLogRepository auditLogRepository, ProfileRepository profileRepository) {
    this.auditLogRepository = auditLogRepository;
    this.profileRepository = profileRepository;
  }

  public void registrar(
      UUID usuarioId, String accion, String tipoEntidad, String entidadId, Map<String, Object> detalle) {
    AuditLogEntity log = new AuditLogEntity();
    if (usuarioId != null) {
      ProfileEntity actor = profileRepository.findById(usuarioId).orElse(null);
      log.setUsuario(actor);
    }
    log.setAccion(accion);
    log.setTipoEntidad(tipoEntidad);
    log.setEntidadId(entidadId);
    log.setDetalle(detalle != null ? detalle : Map.of());
    auditLogRepository.save(log);
  }
}
