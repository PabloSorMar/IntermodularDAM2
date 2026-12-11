package com.vulnfollowup.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

public final class ImportDtos {

  private ImportDtos() {}

  public record VulnerabilityImportItem(
      String identificador,
      String titulo,
      String descripcion,
      String referencias,
      String estado,
      String version_cvss,
      String vector_cvss,
      BigDecimal puntuacion_base,
      String severidad,
      List<String> activos_afectados,
      LocalDate fecha_objetivo) {}

  public record ImportFieldError(int fila, String identificador, String motivo) {}

  public record ImportResultResponse(
      boolean exito,
      boolean rollback_ejecutado,
      int total_recibidos,
      int total_insertados,
      String mensaje,
      List<ImportFieldError> errores) {}

  public record ImportJobStatusResponse(
      String job_id,
      String estado,
      OffsetDateTime iniciado_en,
      OffsetDateTime finalizado_en,
      ImportResultResponse resultado) {}

  public record ImportMetricsResponse(
      int total_importaciones,
      int importaciones_exitosas,
      int importaciones_fallidas,
      int total_vulnerabilidades_importadas) {}
}
