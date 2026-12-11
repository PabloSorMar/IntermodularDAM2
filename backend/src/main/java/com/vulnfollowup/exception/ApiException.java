package com.vulnfollowup.exception;

import java.util.List;
import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {

  private final HttpStatus status;
  private final String codigo;
  private final List<?> errores;

  public ApiException(HttpStatus status, String codigo, String mensaje) {
    this(status, codigo, mensaje, List.of());
  }

  public ApiException(HttpStatus status, String codigo, String mensaje, List<?> errores) {
    super(mensaje);
    this.status = status;
    this.codigo = codigo;
    this.errores = errores == null ? List.of() : errores;
  }

  public HttpStatus getStatus() {
    return status;
  }

  public String getCodigo() {
    return codigo;
  }

  public List<?> getErrores() {
    return errores;
  }
}
