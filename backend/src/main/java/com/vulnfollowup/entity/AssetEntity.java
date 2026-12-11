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
@Table(name = "assets")
public class AssetEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "nombre", nullable = false)
  private String nombre;

  @Column(name = "tipo", nullable = false)
  private String tipo;

  @Column(name = "responsable", nullable = false)
  private String responsable;

  @Column(name = "entorno", nullable = false)
  private String entorno;

  @Column(name = "estado", nullable = false)
  private String estado = "ACTIVO";

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "proveedor_id")
  private ProviderEntity proveedor;

  @Column(name = "fecha_creacion", nullable = false)
  private OffsetDateTime fechaCreacion;

  @PrePersist
  void prePersist() {
    if (fechaCreacion == null) {
      fechaCreacion = OffsetDateTime.now();
    }
    if (estado == null || estado.isBlank()) {
      estado = "ACTIVO";
    }
  }

  public UUID getId() {
    return id;
  }

  public void setId(UUID id) {
    this.id = id;
  }

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public String getTipo() {
    return tipo;
  }

  public void setTipo(String tipo) {
    this.tipo = tipo;
  }

  public String getResponsable() {
    return responsable;
  }

  public void setResponsable(String responsable) {
    this.responsable = responsable;
  }

  public String getEntorno() {
    return entorno;
  }

  public void setEntorno(String entorno) {
    this.entorno = entorno;
  }

  public String getEstado() {
    return estado;
  }

  public void setEstado(String estado) {
    this.estado = estado;
  }

  public ProviderEntity getProveedor() {
    return proveedor;
  }

  public void setProveedor(ProviderEntity proveedor) {
    this.proveedor = proveedor;
  }

  public OffsetDateTime getFechaCreacion() {
    return fechaCreacion;
  }

  public void setFechaCreacion(OffsetDateTime fechaCreacion) {
    this.fechaCreacion = fechaCreacion;
  }
}
