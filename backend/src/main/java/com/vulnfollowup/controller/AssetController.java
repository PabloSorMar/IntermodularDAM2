package com.vulnfollowup.controller;

import com.vulnfollowup.dto.AssetDtos.AssetRequest;
import com.vulnfollowup.dto.AssetDtos.AssetResponse;
import com.vulnfollowup.dto.AssetDtos.AssetStatusRequest;
import com.vulnfollowup.security.AuthenticatedUser;
import com.vulnfollowup.service.AssetService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

  private final AssetService assetService;

  public AssetController(AssetService assetService) {
    this.assetService = assetService;
  }

  @GetMapping
  public List<AssetResponse> listar(
      @RequestParam(required = false) String estado,
      @RequestParam(required = false) String entorno,
      @RequestParam(required = false) UUID proveedorId) {
    return assetService.listar(estado, entorno, proveedorId);
  }

  @GetMapping("/{id}")
  public AssetResponse obtenerPorId(@PathVariable UUID id) {
    return assetService.obtenerPorId(id);
  }

  @PostMapping
  public ResponseEntity<AssetResponse> crear(
      @Valid @RequestBody AssetRequest req, @AuthenticationPrincipal AuthenticatedUser user) {
    AssetResponse created = assetService.crear(req, user != null ? user.id() : null);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PutMapping("/{id}")
  public AssetResponse actualizar(
      @PathVariable UUID id,
      @Valid @RequestBody AssetRequest req,
      @AuthenticationPrincipal AuthenticatedUser user) {
    return assetService.actualizar(id, req, user != null ? user.id() : null);
  }

  @PatchMapping("/{id}/status")
  public AssetResponse cambiarEstado(
      @PathVariable UUID id,
      @Valid @RequestBody AssetStatusRequest req,
      @AuthenticationPrincipal AuthenticatedUser user) {
    return assetService.cambiarEstado(id, req.estado(), user != null ? user.id() : null);
  }
}
