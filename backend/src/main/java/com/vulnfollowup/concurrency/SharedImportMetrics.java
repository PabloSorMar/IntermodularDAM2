package com.vulnfollowup.concurrency;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.stereotype.Component;

import com.vulnfollowup.dto.ImportDtos.ImportJobStatusResponse;
import com.vulnfollowup.dto.ImportDtos.ImportMetricsResponse;
import com.vulnfollowup.dto.ImportDtos.ImportResultResponse;

/**
 * Recurso compartido protegido frente a condiciones de carrera (PSP).
 * Protege la actualización atómica del contador global de importaciones y totales
 * mediante ReentrantLock, y gestiona el estado de trabajos asíncronos con ConcurrentHashMap.
 */
@Component
public class SharedImportMetrics {

  private final ReentrantLock lock = new ReentrantLock();
  private final Map<String, ImportJobStatusResponse> jobs = new ConcurrentHashMap<>();

  private int totalImportaciones = 0;
  private int importacionesExitosas = 0;
  private int importacionesFallidas = 0;
  private int totalVulnerabilidadesImportadas = 0;

  public void registrarResultado(boolean exito, int insertadas) {
    lock.lock();
    try {
      totalImportaciones++;
      if (exito) {
        importacionesExitosas++;
        totalVulnerabilidadesImportadas += Math.max(0, insertadas);
      } else {
        importacionesFallidas++;
      }
    } finally {
      lock.unlock();
    }
  }

  public ImportMetricsResponse snapshot() {
    lock.lock();
    try {
      return new ImportMetricsResponse(
          totalImportaciones,
          importacionesExitosas,
          importacionesFallidas,
          totalVulnerabilidadesImportadas);
    } finally {
      lock.unlock();
    }
  }

  public void reset() {
    lock.lock();
    try {
      totalImportaciones = 0;
      importacionesExitosas = 0;
      importacionesFallidas = 0;
      totalVulnerabilidadesImportadas = 0;
      jobs.clear();
    } finally {
      lock.unlock();
    }
  }

  public ImportJobStatusResponse crearTrabajo(String jobId) {
    ImportJobStatusResponse status =
        new ImportJobStatusResponse(jobId, "EN_PROCESO", OffsetDateTime.now(), null, null);
    jobs.put(jobId, status);
    return status;
  }

  public void finalizarTrabajo(String jobId, ImportResultResponse resultado) {
    ImportJobStatusResponse anterior = jobs.get(jobId);
    OffsetDateTime inicio = anterior != null ? anterior.iniciado_en() : OffsetDateTime.now();
    String estadoFinal = resultado.exito() ? "COMPLETADA" : "FALLIDA";
    jobs.put(
        jobId,
        new ImportJobStatusResponse(jobId, estadoFinal, inicio, OffsetDateTime.now(), resultado));
  }

  public Optional<ImportJobStatusResponse> obtenerTrabajo(String jobId) {
    return Optional.ofNullable(jobs.get(jobId));
  }
}
