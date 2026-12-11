package com.vulnfollowup.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vulnfollowup.entity.ProfileEntity;

public interface ProfileRepository extends JpaRepository<ProfileEntity, UUID> {

  Optional<ProfileEntity> findByEmailIgnoreCase(String email);

  List<ProfileEntity> findByRol(String rol);
}