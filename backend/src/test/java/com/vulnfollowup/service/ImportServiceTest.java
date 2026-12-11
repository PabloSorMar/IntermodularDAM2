package com.vulnfollowup.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.vulnfollowup.concurrency.SharedImportMetrics;
import com.vulnfollowup.dao.VulnerabilityImportJdbcDao;
import com.vulnfollowup.dto.ImportDtos.ImportJobStatusResponse;
import com.vulnfollowup.dto.ImportDtos.VulnerabilityImportItem;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;

class ImportServiceTest {

  @Test
  void unexpectedAsyncFailureFinishesJobAsFailed() throws InterruptedException {
    VulnerabilityImportJdbcDao importDao = mock(VulnerabilityImportJdbcDao.class);
    AuditService auditService = mock(AuditService.class);
    ExecutorService executor = Executors.newSingleThreadExecutor();
    SharedImportMetrics metrics = new SharedImportMetrics();
    List<VulnerabilityImportItem> items = List.of();
    when(importDao.importarLoteTransaccional(items, null))
        .thenThrow(new IllegalStateException("simulated failure"));

    try {
      ImportService service = new ImportService(importDao, executor, metrics, auditService);
      ImportJobStatusResponse started = service.importarAsincrono(items, null);
      long deadline = System.nanoTime() + Duration.ofSeconds(2).toNanos();
      ImportJobStatusResponse status = service.obtenerEstado(started.job_id());

      while ("EN_PROCESO".equals(status.estado()) && System.nanoTime() < deadline) {
        Thread.sleep(10);
        status = service.obtenerEstado(started.job_id());
      }

      assertThat(status.estado()).isEqualTo("FALLIDA");
      assertThat(status.resultado().exito()).isFalse();
      assertThat(status.resultado().mensaje())
          .isEqualTo("La importación no se pudo completar por un error interno.");
      assertThat(metrics.snapshot().importaciones_fallidas()).isEqualTo(1);
    } finally {
      executor.shutdownNow();
    }
  }
}
