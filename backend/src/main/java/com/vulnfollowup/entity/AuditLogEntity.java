package com.vulnfollowup.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.util.Map;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "audit_log")
public class AuditLogEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "usuario_id")
  private ProfileEntity usuario;

  @Column(name = "accion", nullable = false)
  private String accion;

  @Column(name = "tipo_entidad", nullable = false)
  private String tipoEntidad;

  @Column(name = "entidad_id")
  private String entidadId;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "detalle", nullable = false)
  private Map<String, Object> detalle = Map.of();

  @Column(name = "fecha_creacion", nullable = false)
  private OffsetDateTime fechaCreacion;

  @PrePersist
  void prePersist() {
    if (fechaCreacion == null) {
      fechaCreacion = OffsetDateTime.now();
    }
    if (detalle == null) {
      detalle = Map.of();
    }
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public ProfileEntity getUsuario() {
    return usuario;
  }

  public void setUsuario(ProfileEntity usuario) {
    this.usuario = usuario;
  }

  public String getAccion() {
    return accion;
  }

  public void setAccion(String accion) {
    this.accion = accion;
  }

  public String getTipoEntidad() {
    return tipoEntidad;
  }

  public void setTipoEntidad(String tipoEntidad) {
    this.tipoEntidad = tipoEntidad;
  }

  public String getEntidadId() {
    return entidadId;
  }

  public void setEntidadId(String entidadId) {
    this.entidadId = entidadId;
  }

  public Map<String, Object> getDetalle() {
    return detalle;
  }

  public void setDetalle(Map<String, Object> detalle) {
    this.detalle = detalle;
  }

  public OffsetDateTime getFechaCreacion() {
    return fechaCreacion;
  }

  public void setFechaCreacion(OffsetDateTime fechaCreacion) {
    this.fechaCreacion = fechaCreacion;
  }
}
