package com.vulnfollowup.service;

import com.vulnfollowup.dto.AssetDtos.AssetRequest;
import com.vulnfollowup.dto.AssetDtos.AssetResponse;
import com.vulnfollowup.entity.AssetEntity;
import com.vulnfollowup.entity.ProviderEntity;
import com.vulnfollowup.exception.ApiException;
import com.vulnfollowup.repository.AssetRepository;
import com.vulnfollowup.repository.ProviderRepository;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssetService {

  private static final Set<String> ENTORNOS_VALIDOS =
      Set.of("PRODUCCION", "PREPRODUCCION", "DESARROLLO", "PRUEBAS");
  private static final Set<String> ESTADOS_VALIDOS = Set.of("ACTIVO", "INACTIVO");

  private final AssetRepository assetRepository;
  private final ProviderRepository providerRepository;
  private final AuditService auditService;

  public AssetService(
      AssetRepository assetRepository,
      ProviderRepository providerRepository,
      AuditService auditService) {
    this.assetRepository = assetRepository;
    this.providerRepository = providerRepository;
    this.auditService = auditService;
  }

  @Transactional(readOnly = true)
  public List<AssetResponse> listar(String estado, String entorno, UUID proveedorId) {
    return assetRepository.findAllByOrderByNombreAsc().stream()
        .filter(a -> estado == null || estado.isBlank() || a.getEstado().equalsIgnoreCase(estado.trim()))
        .filter(
            a -> entorno == null || entorno.isBlank() || a.getEntorno().equalsIgnoreCase(entorno.trim()))
        .filter(
            a ->
                proveedorId == null
                    || (a.getProveedor() != null && proveedorId.equals(a.getProveedor().getId())))
        .map(this::toResponse)
        .toList();
  }

  @Transactional(readOnly = true)
  public AssetResponse obtenerPorId(UUID id) {
    AssetEntity entity =
        assetRepository
            .findById(id)
            .orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "ACTIVO_NO_ENCONTRADO", "Activo no encontrado."));
    return toResponse(entity);
  }

  @Transactional
  public AssetResponse crear(AssetRequest req, UUID usuarioId) {
    String entorno = normalizarEntorno(req.entorno());
    String estado =
        (req.estado() == null || req.estado().isBlank()) ? "ACTIVO" : normalizarEstado(req.estado());

    AssetEntity entity = new AssetEntity();
    entity.setNombre(req.nombre().trim());
    entity.setTipo(req.tipo().trim());
    entity.setResponsable(req.responsable().trim());
    entity.setEntorno(entorno);
    entity.setEstado(estado);
    if (req.proveedor_id() != null) {
      entity.setProveedor(buscarProveedor(req.proveedor_id()));
    }

    AssetEntity saved = assetRepository.save(entity);
    auditService.registrar(
        usuarioId, "CREAR_ACTIVO", "ASSET", saved.getId().toString(), Map.of("nombre", saved.getNombre()));
    return toResponse(saved);
  }

  @Transactional
  public AssetResponse actualizar(UUID id, AssetRequest req, UUID usuarioId) {
    AssetEntity entity =
        assetRepository
            .findById(id)
            .orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "ACTIVO_NO_ENCONTRADO", "Activo no encontrado."));

    entity.setNombre(req.nombre().trim());
    entity.setTipo(req.tipo().trim());
    entity.setResponsable(req.responsable().trim());
    entity.setEntorno(normalizarEntorno(req.entorno()));
    if (req.estado() != null && !req.estado().isBlank()) {
      entity.setEstado(normalizarEstado(req.estado()));
    }
    entity.setProveedor(req.proveedor_id() != null ? buscarProveedor(req.proveedor_id()) : null);

    AssetEntity saved = assetRepository.save(entity);
    auditService.registrar(
        usuarioId,
        "ACTUALIZAR_ACTIVO",
        "ASSET",
        saved.getId().toString(),
        Map.of("nombre", saved.getNombre(), "estado", saved.getEstado()));
    return toResponse(saved);
  }

  @Transactional
  public AssetResponse cambiarEstado(UUID id, String nuevoEstado, UUID usuarioId) {
    AssetEntity entity =
        assetRepository
            .findById(id)
            .orElseThrow(
                () -> new ApiException(HttpStatus.NOT_FOUND, "ACTIVO_NO_ENCONTRADO", "Activo no encontrado."));
    String estadoNorm = normalizarEstado(nuevoEstado);
    entity.setEstado(estadoNorm);
    AssetEntity saved = assetRepository.save(entity);

    auditService.registrar(
        usuarioId,
        "CAMBIAR_ESTADO_ACTIVO",
        "ASSET",
        saved.getId().toString(),
        Map.of("estado", estadoNorm));
    return toResponse(saved);
  }

  public AssetResponse toResponse(AssetEntity a) {
    ProviderEntity p = a.getProveedor();
    return new AssetResponse(
        a.getId(),
        a.getNombre(),
        a.getTipo(),
        a.getResponsable(),
        a.getEntorno(),
        a.getEstado(),
        p != null ? p.getId() : null,
        p != null ? p.getNombre() : null,
        a.getFechaCreacion());
  }

  private ProviderEntity buscarProveedor(UUID proveedorId) {
    return providerRepository
        .findById(proveedorId)
        .orElseThrow(
            () ->
                new ApiException(
                    HttpStatus.BAD_REQUEST, "PROVEEDOR_NO_ENCONTRADO", "El proveedor indicado no existe."));
  }

  private String normalizarEntorno(String entorno) {
    String norm = entorno == null ? "" : entorno.trim().toUpperCase(Locale.ROOT);
    if (!ENTORNOS_VALIDOS.contains(norm)) {
      throw new ApiException(
          HttpStatus.BAD_REQUEST,
          "ENTORNO_INVALIDO",
          "Entorno no válido. Valores permitidos: PRODUCCION, PREPRODUCCION, DESARROLLO, PRUEBAS.");
    }
    return norm;
  }

  private String normalizarEstado(String estado) {
    String norm = estado == null ? "" : estado.trim().toUpperCase(Locale.ROOT);
    if (!ESTADOS_VALIDOS.contains(norm)) {
      throw new ApiException(
          HttpStatus.BAD_REQUEST,
          "ESTADO_INVALIDO",
          "Estado de activo no válido. Valores permitidos: ACTIVO, INACTIVO.");
    }
    return norm;
  }
}
