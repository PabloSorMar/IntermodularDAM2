package com.vulnfollowup.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vulnfollowup.entity.AuditLogEntity;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

  List<AuditLogEntity> findTop50ByOrderByFechaCreacionDesc();
}
