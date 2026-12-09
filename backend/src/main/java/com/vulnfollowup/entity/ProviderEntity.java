package com.vulnfollowup.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "providers")
public class ProviderEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "nombre", nullable = false)
  private String nombre;

  @Column(name = "servicio_prestado", nullable = false)
  private String servicioPrestado;

  @Column(name = "criticidad", nullable = false)
  private String criticidad;

  @Column(name = "contrato")
  private String contrato;

  @Column(name = "fecha_revision")
  private LocalDate fechaRevision;

  @Column(name = "contacto")
  private String contacto;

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

  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public String getServicioPrestado() {
    return servicioPrestado;
  }

  public void setServicioPrestado(String servicioPrestado) {
    this.servicioPrestado = servicioPrestado;
  }

  public String getCriticidad() {
    return criticidad;
  }

  public void setCriticidad(String criticidad) {
    this.criticidad = criticidad;
  }

  public String getContrato() {
    return contrato;
  }

  public void setContrato(String contrato) {
    this.contrato = contrato;
  }

  public LocalDate getFechaRevision() {
    return fechaRevision;
  }

  public void setFechaRevision(LocalDate fechaRevision) {
    this.fechaRevision = fechaRevision;
  }

  public String getContacto() {
    return contacto;
  }

  public void setContacto(String contacto) {
    this.contacto = contacto;
  }

  public OffsetDateTime getFechaCreacion() {
    return fechaCreacion;
  }

  public void setFechaCreacion(OffsetDateTime fechaCreacion) {
    this.fechaCreacion = fechaCreacion;
  }
}
