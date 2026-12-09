package com.vulnfollowup.service;

import com.vulnfollowup.exception.ApiException;
import java.math.BigDecimal;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Valida la coherencia obligatoria de CVSS Base (Apartado 3 del enunciado):
 * versión (3.1 / 4.0) <-> prefijo del vector <-> puntuación Base (0.0–10.0) <-> severidad.
 */
@Component
public class CvssValidator {

  private static final BigDecimal ZERO = BigDecimal.ZERO;
  private static final BigDecimal FOUR = new BigDecimal("4.0");
  private static final BigDecimal SEVEN = new BigDecimal("7.0");
  private static final BigDecimal NINE = new BigDecimal("9.0");
  private static final BigDecimal TEN = new BigDecimal("10.0");

  public static final Set<String> VERSIONES_VALIDAS = Set.of("3.1", "4.0");
  public static final Set<String> ESTADOS_VULNERABILIDAD =
      Set.of("ABIERTA", "PENDIENTE_REMEDIACION", "RESUELTA", "CERRADA");

  public String validarYObtenerError(
      String versionCvss, String vectorCvss, BigDecimal puntuacionBase, String severidad) {
    if (versionCvss == null || !VERSIONES_VALIDAS.contains(versionCvss.trim())) {
      return "La versión CVSS debe ser '3.1' o '4.0'.";
    }
    String ver = versionCvss.trim();

    if (vectorCvss == null || vectorCvss.isBlank()) {
      return "El vector CVSS Base es obligatorio.";
    }
    String prefijoEsperado = "CVSS:" + ver + "/";
    if (!vectorCvss.trim().startsWith(prefijoEsperado)) {
      return "El vector CVSS no coincide con la versión "
          + ver
          + " (debe empezar por '"
          + prefijoEsperado
          + "').";
    }

    if (puntuacionBase == null
        || puntuacionBase.compareTo(ZERO) < 0
        || puntuacionBase.compareTo(TEN) > 0) {
      return "La puntuación Base CVSS debe estar entre 0.0 y 10.0.";
    }

    String severidadEsperada = calcularSeveridad(puntuacionBase);
    if (severidad == null || !severidadEsperada.equalsIgnoreCase(severidad.trim())) {
      return "Severidad incoherente: para una puntuación de "
          + puntuacionBase
          + " corresponde '"
          + severidadEsperada
          + "' y se recibió '"
          + severidad
          + "'.";
    }
    return null;
  }

  public void validarOLanzar(
      String versionCvss, String vectorCvss, BigDecimal puntuacionBase, String severidad) {
    String error = validarYObtenerError(versionCvss, vectorCvss, puntuacionBase, severidad);
    if (error != null) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "CVSS_INVALIDO", error);
    }
  }

  public String calcularSeveridad(BigDecimal puntuacionBase) {
    if (puntuacionBase.compareTo(ZERO) == 0) {
      return "NINGUNA";
    }
    if (puntuacionBase.compareTo(FOUR) < 0) {
      return "BAJA";
    }
    if (puntuacionBase.compareTo(SEVEN) < 0) {
      return "MEDIA";
    }
    if (puntuacionBase.compareTo(NINE) < 0) {
      return "ALTA";
    }
    return "CRITICA";
  }

  public String lecturaCliente(String severidad) {
    if (severidad == null) {
      return "";
    }
    return switch (severidad.toUpperCase()) {
      case "NINGUNA" -> "No supone riesgo técnico.";
      case "BAJA" -> "Riesgo limitado; se planifica su corrección.";
      case "MEDIA" -> "Debe corregirse en un plazo razonable.";
      case "ALTA" -> "Requiere atención prioritaria.";
      case "CRITICA" -> "Requiere actuación inmediata.";
      default -> "";
    };
  }
}
