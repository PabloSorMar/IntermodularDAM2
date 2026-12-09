package com.vulnfollowup.dao;

import com.vulnfollowup.dto.DashboardDtos.DashboardSummaryResponse;
import com.vulnfollowup.dto.ProviderDtos.ProviderPendingVulnerability;
import java.sql.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * DAO JDBC con JdbcTemplate para consultas agregadas del dashboard e informes por proveedor (AD + SGE).
 */
@Repository
public class DashboardJdbcDao {

  private final JdbcTemplate jdbcTemplate;

  public DashboardJdbcDao(JdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  public DashboardSummaryResponse obtenerResumenDashboard() {
    Map<String, Long> porSeveridad = new LinkedHashMap<>();
    porSeveridad.put("CRITICA", 0L);
    porSeveridad.put("ALTA", 0L);
    porSeveridad.put("MEDIA", 0L);
    porSeveridad.put("BAJA", 0L);
    porSeveridad.put("NINGUNA", 0L);

    jdbcTemplate.query(
        "select severidad, count(*) as total from vulnerabilities group by severidad",
        rs -> {
          porSeveridad.put(rs.getString("severidad"), rs.getLong("total"));
        });

    Map<String, Long> porEstado = new LinkedHashMap<>();
    porEstado.put("ABIERTA", 0L);
    porEstado.put("PENDIENTE_REMEDIACION", 0L);
    porEstado.put("RESUELTA", 0L);
    porEstado.put("CERRADA", 0L);

    jdbcTemplate.query(
        "select estado, count(*) as total from vulnerabilities group by estado",
        rs -> {
          porEstado.put(rs.getString("estado"), rs.getLong("total"));
        });

    long totalVulns = porEstado.values().stream().mapToLong(Long::longValue).sum();
    long abiertasOPendientes =
        porEstado.getOrDefault("ABIERTA", 0L) + porEstado.getOrDefault("PENDIENTE_REMEDIACION", 0L);

    Long criticasAbiertas =
        jdbcTemplate.queryForObject(
            """
            select count(*) from vulnerabilities
            where severidad = 'CRITICA'
              and estado in ('ABIERTA', 'PENDIENTE_REMEDIACION')
            """,
            Long.class);

    Long totalActivos = jdbcTemplate.queryForObject("select count(*) from assets", Long.class);
    Long totalProveedores =
        jdbcTemplate.queryForObject("select count(*) from providers", Long.class);

    return new DashboardSummaryResponse(
        totalVulns,
        abiertasOPendientes,
        criticasAbiertas != null ? criticasAbiertas : 0L,
        totalActivos != null ? totalActivos : 0L,
        totalProveedores != null ? totalProveedores : 0L,
        porSeveridad,
        porEstado);
  }

  public List<ProviderPendingVulnerability> obtenerPendientesPorProveedor(UUID proveedorId) {
    String sql =
        """
        select v.id, v.identificador, v.titulo, v.estado,
               v.puntuacion_base, v.severidad, v.fecha_objetivo,
               a.nombre as activo_nombre
          from vulnerabilities v
          join vulnerability_assets va on va.vulnerabilidad_id = v.id
          join assets a on a.id = va.activo_id
         where a.proveedor_id = ?
           and v.estado in ('ABIERTA', 'PENDIENTE_REMEDIACION')
         order by v.puntuacion_base desc, v.fecha_objetivo asc, v.identificador asc
        """;

    return jdbcTemplate.query(
        sql,
        (rs, rowNum) -> {
          Date fechaObj = rs.getDate("fecha_objetivo");
          return new ProviderPendingVulnerability(
              rs.getObject("id", UUID.class),
              rs.getString("identificador"),
              rs.getString("titulo"),
              rs.getString("estado"),
              rs.getBigDecimal("puntuacion_base"),
              rs.getString("severidad"),
              fechaObj != null ? fechaObj.toLocalDate() : null,
              rs.getString("activo_nombre"));
        },
        proveedorId);
  }

  public int contarCriticasPendientesPorProveedor(UUID proveedorId) {
    String sql =
        """
        select count(distinct v.id)
          from vulnerabilities v
          join vulnerability_assets va on va.vulnerabilidad_id = v.id
          join assets a on a.id = va.activo_id
         where a.proveedor_id = ?
           and v.severidad = 'CRITICA'
           and v.estado in ('ABIERTA', 'PENDIENTE_REMEDIACION')
        """;
    Integer count = jdbcTemplate.queryForObject(sql, Integer.class, proveedorId);
    return count != null ? count : 0;
  }
}
