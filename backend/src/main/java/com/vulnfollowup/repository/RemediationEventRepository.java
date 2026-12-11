package com.vulnfollowup.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vulnfollowup.entity.RemediationEventEntity;

public interface RemediationEventRepository extends JpaRepository<RemediationEventEntity, UUID> {

  List<RemediationEventEntity> findByVulnerabilidadIdOrderByFechaCreacionDesc(UUID vulnerabilidadId);
}
