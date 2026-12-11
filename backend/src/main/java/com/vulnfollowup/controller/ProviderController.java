package com.vulnfollowup.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vulnfollowup.dto.ProviderDtos.ProviderReportResponse;
import com.vulnfollowup.dto.ProviderDtos.ProviderRequest;
import com.vulnfollowup.dto.ProviderDtos.ProviderResponse;
import com.vulnfollowup.security.AuthenticatedUser;
import com.vulnfollowup.service.ProviderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/providers")
public class ProviderController {

  private final ProviderService providerService;

  public ProviderController(ProviderService providerService) {
    this.providerService = providerService;
  }

  @GetMapping
  public List<ProviderResponse> listar() {
    return providerService.listar();
  }

  @GetMapping("/{id}")
  public ProviderResponse obtenerPorId(@PathVariable UUID id) {
    return providerService.obtenerPorId(id);
  }

  @PostMapping
  public ResponseEntity<ProviderResponse> crear(
      @Valid @RequestBody ProviderRequest req, @AuthenticationPrincipal AuthenticatedUser user) {
    ProviderResponse created = providerService.crear(req, user != null ? user.id() : null);
    return ResponseEntity.status(HttpStatus.CREATED).body(created);
  }

  @PutMapping("/{id}")
  public ProviderResponse actualizar(
      @PathVariable UUID id,
      @Valid @RequestBody ProviderRequest req,
      @AuthenticationPrincipal AuthenticatedUser user) {
    return providerService.actualizar(id, req, user != null ? user.id() : null);
  }

  @GetMapping("/{id}/report")
  public ProviderReportResponse obtenerInforme(@PathVariable UUID id) {
    return providerService.obtenerInforme(id);
  }
}
