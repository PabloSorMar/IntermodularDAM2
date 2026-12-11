package com.vulnfollowup.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vulnfollowup.entity.AssetEntity;

public interface AssetRepository extends JpaRepository<AssetEntity, UUID> {

  Optional<AssetEntity> findByNombreIgnoreCase(String nombre);

  List<AssetEntity> findByProveedorIdOrderByNombreAsc(UUID proveedorId);

  List<AssetEntity> findByEstadoOrderByNombreAsc(String estado);

  List<AssetEntity> findAllByOrderByNombreAsc();
}
