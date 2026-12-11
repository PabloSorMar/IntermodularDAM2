package com.vulnfollowup.dto;

import java.util.Map;

public final class DashboardDtos {

  private DashboardDtos() {}

  public record DashboardSummaryResponse(
      long total_vulnerabilidades,
      long abiertas_o_pendientes,
      long criticas_abiertas,
      long total_activos,
      long total_proveedores,
      Map<String, Long> por_severidad,
      Map<String, Long> por_estado) {}
}
