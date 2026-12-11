package com.vulnfollowup.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ProviderDtos {

  private ProviderDtos() {}

  public record ProviderRequest(
      @NotBlank(message = "es obligatorio") String nombre,
      @NotBlank(message = "es obligatorio") String servicio_prestado,
      @NotBlank(message = "es obligatorio") String criticidad,
      String contrato,
      LocalDate fecha_revision,
      String contacto) {}

  public record ProviderResponse(
      UUID id,
      String nombre,
      String servicio_prestado,
      String criticidad,
      String contrato,
      LocalDate fecha_revision,
      String contacto,
      long total_activos,
      boolean en_riesgo,
      List<String> motivos_riesgo,
      OffsetDateTime fecha_creacion) {}

  public record ProviderPendingVulnerability(
      UUID id,
      String identificador,
      String titulo,
      String estado,
      BigDecimal puntuacion_base,
      String severidad,
      LocalDate fecha_objetivo,
      String activo_nombre) {}

  public record ProviderReportResponse(
      ProviderResponse proveedor,
      List<AssetDtos.AssetResponse> activos,
      int total_pendientes,
      int total_criticas_pendientes,
      List<ProviderPendingVulnerability> vulnerabilidades_pendientes) {}
}
