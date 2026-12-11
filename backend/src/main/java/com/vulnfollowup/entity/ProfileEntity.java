package com.vulnfollowup.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "profiles")
public class ProfileEntity {

  @Id
  private UUID id;

  @Column(name = "email", unique = true)
  private String email;

  @Column(name = "nombre_completo", nullable = false)
  private String nombreCompleto = "";

  @Column(name = "rol", nullable = false)
  private String rol = "VIEWER";

  @Column(name = "activo", nullable = false)
  private boolean activo = true;

  @Column(name = "fecha_creacion", nullable = false)
  private OffsetDateTime fechaCreacion;

  @PrePersist
  void prePersist() {
    if (fechaCreacion == null) {
      fechaCreacion = OffsetDateTime.now();
    }
    if (nombreCompleto == null) {
      nombreCompleto = "";
    }
    if (rol == null || rol.isBlank()) {
      rol = "VIEWER";
    }
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getNombreCompleto() {
    return nombreCompleto;
  }

  public void setNombreCompleto(String nombreCompleto) {
    this.nombreCompleto = nombreCompleto;
  }

  public String getRol() {
    return rol;
  }

  public void setRol(String rol) {
    this.rol = rol;
  }

  public boolean isActivo() {
    return activo;
  }

  public void setActivo(boolean activo) {
    this.activo = activo;
  }

  public OffsetDateTime getFechaCreacion() {
    return fechaCreacion;
  }

  public void setFechaCreacion(OffsetDateTime fechaCreacion) {
    this.fechaCreacion = fechaCreacion;
  }
}
