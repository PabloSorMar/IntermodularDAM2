package com.vulnfollowup.repository;

import com.vulnfollowup.entity.ProfileEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfileRepository extends JpaRepository<ProfileEntity, UUID> {

  Optional<ProfileEntity> findByEmailIgnoreCase(String email);

  List<ProfileEntity> findByRol(String rol);
}
