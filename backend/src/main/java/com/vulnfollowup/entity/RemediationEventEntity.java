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
import java.util.UUID;

@Entity
@Table(name = "remediation_events")
public class RemediationEventEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "vulnerabilidad_id", nullable = false)
  private VulnerabilityEntity vulnerabilidad;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "autor_id")
  private ProfileEntity autor;

  @Column(name = "estado_anterior")
  private String estadoAnterior;

  @Column(name = "estado_nuevo", nullable = false)
  private String estadoNuevo;

  @Column(name = "comentario")
  private String comentario;

  @Column(name = "evidencia")
  private String evidencia;

  @Column(name = "fecha_creacion", nullable = false)
  private OffsetDateTime fechaCreacion;

  @PrePersist
  void prePersist() {
    if (fechaCreacion == null) {
      fechaCreacion = OffsetDateTime.now();
    }
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public VulnerabilityEntity getVulnerabilidad() {
    return vulnerabilidad;
  }

  public void setVulnerabilidad(VulnerabilityEntity vulnerabilidad) {
    this.vulnerabilidad = vulnerabilidad;
  }

  public ProfileEntity getAutor() {
    return autor;
  }

  public void setAutor(ProfileEntity autor) {
    this.autor = autor;
  }

  public String getEstadoAnterior() {
    return estadoAnterior;
  }

  public void setEstadoAnterior(String estadoAnterior) {
    this.estadoAnterior = estadoAnterior;
  }

  public String getEstadoNuevo() {
    return estadoNuevo;
  }

  public void setEstadoNuevo(String estadoNuevo) {
    this.estadoNuevo = estadoNuevo;
  }

  public String getComentario() {
    return comentario;
  }

  public void setComentario(String comentario) {
    this.comentario = comentario;
  }

  public String getEvidencia() {
    return evidencia;
  }

  public void setEvidencia(String evidencia) {
    this.evidencia = evidencia;
  }

  public OffsetDateTime getFechaCreacion() {
    return fechaCreacion;
  }

  public void setFechaCreacion(OffsetDateTime fechaCreacion) {
    this.fechaCreacion = fechaCreacion;
  }
}
