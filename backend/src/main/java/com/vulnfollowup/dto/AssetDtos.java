package com.vulnfollowup.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class AssetDtos {

  private AssetDtos() {}

  public record AssetRequest(
      @NotBlank(message = "es obligatorio") String nombre,
      @NotBlank(message = "es obligatorio") String tipo,
      @NotBlank(message = "es obligatorio") String responsable,
      @NotBlank(message = "es obligatorio") String entorno,
      String estado,
      UUID proveedor_id) {}

  public record AssetStatusRequest(@NotBlank(message = "es obligatorio") String estado) {}

  public record AssetResponse(
      UUID id,
      String nombre,
      String tipo,
      String responsable,
      String entorno,
      String estado,
      UUID proveedor_id,
      String proveedor_nombre,
      OffsetDateTime fecha_creacion) {}
}
