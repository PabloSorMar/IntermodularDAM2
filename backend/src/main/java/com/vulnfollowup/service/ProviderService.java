package com.vulnfollowup.service;

import com.vulnfollowup.dao.DashboardJdbcDao;
import com.vulnfollowup.dto.AssetDtos.AssetResponse;
import com.vulnfollowup.dto.ProviderDtos.ProviderPendingVulnerability;
import com.vulnfollowup.dto.ProviderDtos.ProviderReportResponse;
import com.vulnfollowup.dto.ProviderDtos.ProviderRequest;
import com.vulnfollowup.dto.ProviderDtos.ProviderResponse;
import com.vulnfollowup.entity.ProviderEntity;
import com.vulnfollowup.exception.ApiException;
import com.vulnfollowup.repository.AssetRepository;
import com.vulnfollowup.repository.ProviderRepository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de gestión de proveedores TIC (SGE · DORA).
 * Aplica la regla de negocio "en riesgo":
 *  - Proveedor de criticidad CRITICA o ALTA con vulnerabilidades CRITICAS abiertas/pendientes, o
 *  - Fecha de revisión contractual vencida.
 */
@Service
public class ProviderService {

  private static final Set<String> CRITICIDADES_VALIDAS = Set.of("BAJA", "MEDIA", "ALTA", "CRITICA");

  private final ProviderRepository providerRepository;
  private final AssetRepository assetRepository;
  private final AssetService assetService;
  private final DashboardJdbcDao dashboardJdbcDao;
  private final AuditService auditService;

  public ProviderService(
      ProviderRepository providerRepository,
      AssetRepository assetRepository,
      AssetService assetService,
      DashboardJdbcDao dashboardJdbcDao,
      AuditService auditService) {
    this.providerRepository = providerRepository;
    this.assetRepository = assetRepository;
    this.assetService = assetService;
    this.dashboardJdbcDao = dashboardJdbcDao;
    this.auditService = auditService;
  }

  @Transactional(readOnly = true)
  public List<ProviderResponse> listar() {
    return providerRepository.findAllByOrderByNombreAsc().stream()
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public ProviderResponse obtenerPorId(UUID id) {
    ProviderEntity entity =
        providerRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ApiException(
                        HttpStatus.NOT_FOUND, "PROVEEDOR_NO_ENCONTRADO", "Proveedor TIC no encontrado."));
    return toResponse(entity);
  }

  @Transactional
  public ProviderResponse crear(ProviderRequest req, UUID usuarioId) {
    ProviderEntity entity = new ProviderEntity();
    entity.setNombre(req.nombre().trim());
    entity.setServicioPrestado(req.servicio_prestado().trim());
    entity.setCriticidad(normalizarCriticidad(req.criticidad()));
    entity.setContrato(req.contrato());
    entity.setFechaRevision(req.fecha_revision());
    entity.setContacto(req.contacto());

    ProviderEntity saved = providerRepository.save(entity);
    auditService.registrar(
        usuarioId,
        "CREAR_PROVEEDOR",
        "PROVIDER",
        saved.getId().toString(),
        Map.of("nombre", saved.getNombre(), "criticidad", saved.getCriticidad()));
    return toResponse(saved);
  }

  @Transactional
  public ProviderResponse actualizar(UUID id, ProviderRequest req, UUID usuarioId) {
    ProviderEntity entity =
        providerRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ApiException(
                        HttpStatus.NOT_FOUND, "PROVEEDOR_NO_ENCONTRADO", "Proveedor TIC no encontrado."));

    entity.setNombre(req.nombre().trim());
    entity.setServicioPrestado(req.servicio_prestado().trim());
    entity.setCriticidad(normalizarCriticidad(req.criticidad()));
    entity.setContrato(req.contrato());
    entity.setFechaRevision(req.fecha_revision());
    entity.setContacto(req.contacto());

    ProviderEntity saved = providerRepository.save(entity);
    auditService.registrar(
        usuarioId,
        "ACTUALIZAR_PROVEEDOR",
        "PROVIDER",
        saved.getId().toString(),
        Map.of("nombre", saved.getNombre(), "criticidad", saved.getCriticidad()));
    return toResponse(saved);
  }

  @Transactional(readOnly = true)
  public ProviderReportResponse obtenerInforme(UUID id) {
    ProviderEntity entity =
        providerRepository
            .findById(id)
            .orElseThrow(
                () ->
                    new ApiException(
                        HttpStatus.NOT_FOUND, "PROVEEDOR_NO_ENCONTRADO", "Proveedor TIC no encontrado."));

    List<AssetResponse> activos =
        assetRepository.findByProveedorIdOrderByNombreAsc(id).stream()
            .map(assetService::toResponse)
            .toList();
    List<ProviderPendingVulnerability> pendientes =
        dashboardJdbcDao.obtenerPendientesPorProveedor(id);
    int criticasPendientes = dashboardJdbcDao.contarCriticasPendientesPorProveedor(id);

    ProviderResponse proveedorDto = toResponse(entity, activos.size(), criticasPendientes);
    return new ProviderReportResponse(
        proveedorDto, activos, pendientes.size(), criticasPendientes, pendientes);
  }

  private ProviderResponse toResponse(ProviderEntity p) {
    long totalActivos = assetRepository.findByProveedorIdOrderByNombreAsc(p.getId()).size();
    int criticasPendientes = dashboardJdbcDao.contarCriticasPendientesPorProveedor(p.getId());
    return toResponse(p, totalActivos, criticasPendientes);
  }

  private ProviderResponse toResponse(
      ProviderEntity p, long totalActivos, int criticasPendientes) {
    List<String> motivosRiesgo = new ArrayList<>();

    boolean criticidadElevada =
        "CRITICA".equalsIgnoreCase(p.getCriticidad()) || "ALTA".equalsIgnoreCase(p.getCriticidad());
    if (criticidadElevada && criticasPendientes > 0) {
      motivosRiesgo.add(
          "Proveedor de criticidad "
              + p.getCriticidad()
              + " con "
              + criticasPendientes
              + " vulnerabilidad(es) crítica(s) pendiente(s).");
    }

    if (p.getFechaRevision() != null && p.getFechaRevision().isBefore(LocalDate.now())) {
      motivosRiesgo.add("Fecha de revisión contractual vencida (" + p.getFechaRevision() + ").");
    }

    return new ProviderResponse(
        p.getId(),
        p.getNombre(),
        p.getServicioPrestado(),
        p.getCriticidad(),
        p.getContrato(),
        p.getFechaRevision(),
        p.getContacto(),
        totalActivos,
        !motivosRiesgo.isEmpty(),
        motivosRiesgo,
        p.getFechaCreacion());
  }

  private String normalizarCriticidad(String criticidad) {
    String norm = criticidad == null ? "" : criticidad.trim().toUpperCase(Locale.ROOT);
    if (!CRITICIDADES_VALIDAS.contains(norm)) {
      throw new ApiException(
          HttpStatus.BAD_REQUEST,
          "CRITICIDAD_INVALIDA",
          "Criticidad no válida. Valores permitidos: BAJA, MEDIA, ALTA, CRITICA.");
    }
    return norm;
  }
}
