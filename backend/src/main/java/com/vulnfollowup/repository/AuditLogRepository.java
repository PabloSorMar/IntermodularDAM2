package com.vulnfollowup.repository;

import com.vulnfollowup.entity.AuditLogEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

  List<AuditLogEntity> findTop50ByOrderByFechaCreacionDesc();
}
