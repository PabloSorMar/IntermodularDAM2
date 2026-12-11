package com.vulnfollowup.service;

import com.vulnfollowup.concurrency.SharedImportMetrics;
import com.vulnfollowup.dao.VulnerabilityImportJdbcDao;
import com.vulnfollowup.dto.ImportDtos.ImportFieldError;
import com.vulnfollowup.dto.ImportDtos.ImportJobStatusResponse;
import com.vulnfollowup.dto.ImportDtos.ImportMetricsResponse;
import com.vulnfollowup.dto.ImportDtos.ImportResultResponse;
import com.vulnfollowup.dto.ImportDtos.VulnerabilityImportItem;
import com.vulnfollowup.exception.ApiException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Orquesta la importación JSON transaccional (síncrona o asíncrona vía ExecutorService). */
@Service
public class ImportService {

  private static final Logger LOGGER = LoggerFactory.getLogger(ImportService.class);

  private final VulnerabilityImportJdbcDao importJdbcDao;
  private final ExecutorService backgroundExecutor;
  private final SharedImportMetrics metrics;
  private final AuditService auditService;

  public ImportService(
      VulnerabilityImportJdbcDao importJdbcDao,
      ExecutorService backgroundExecutor,
      SharedImportMetrics metrics,
      AuditService auditService) {
    this.importJdbcDao = importJdbcDao;
    this.backgroundExecutor = backgroundExecutor;
    this.metrics = metrics;
    this.auditService = auditService;
  }

  public ImportResultResponse importarSincrono(List<VulnerabilityImportItem> items, UUID usuarioId) {
    ImportResultResponse resultado = importJdbcDao.importarLoteTransaccional(items, usuarioId);
    metrics.registrarResultado(resultado.exito(), resultado.total_insertados());
    registrarAuditoria(usuarioId, resultado);
    return resultado;
  }

  public ImportJobStatusResponse importarAsincrono(
      List<VulnerabilityImportItem> items, UUID usuarioId) {
    String jobId = UUID.randomUUID().toString();
    ImportJobStatusResponse estadoInicial = metrics.crearTrabajo(jobId);

    backgroundExecutor.execute(
        () -> {
          ImportResultResponse res;
          try {
            res = importJdbcDao.importarLoteTransaccional(items, usuarioId);
          } catch (RuntimeException ex) {
            LOGGER.error("Error inesperado en el trabajo de importación {}.", jobId, ex);
            res =
                new ImportResultResponse(
                    false,
                    false,
                    items == null ? 0 : items.size(),
                    0,
                    "La importación no se pudo completar por un error interno.",
                    List.of(
                        new ImportFieldError(
                            0, "", "Error inesperado durante la importación.")));
          }
          metrics.registrarResultado(res.exito(), res.total_insertados());
          metrics.finalizarTrabajo(jobId, res);
          registrarAuditoria(usuarioId, res);
        });

    return estadoInicial;
  }

  public ImportJobStatusResponse obtenerEstado(String jobId) {
    return metrics
        .obtenerTrabajo(jobId)
        .orElseThrow(
            () ->
                new ApiException(
                    HttpStatus.NOT_FOUND,
                    "TRABAJO_NO_ENCONTRADO",
                    "No existe ningún trabajo de importación con ID " + jobId));
  }

  public ImportMetricsResponse obtenerMetricas() {
    return metrics.snapshot();
  }

  private void registrarAuditoria(UUID usuarioId, ImportResultResponse r) {
    auditService.registrar(
        usuarioId,
        "IMPORTAR_VULNERABILIDADES",
        "VULNERABILITY",
        null,
        Map.of(
            "exito", r.exito(),
            "recibidos", r.total_recibidos(),
            "insertados", r.total_insertados(),
            "rollback", r.rollback_ejecutado()));
  }
}
