package com.vulnfollowup.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vulnfollowup.entity.ProviderEntity;

public interface ProviderRepository extends JpaRepository<ProviderEntity, UUID> {

  Optional<ProviderEntity> findByNombreIgnoreCase(String nombre);

  List<ProviderEntity> findAllByOrderByNombreAsc();
}
