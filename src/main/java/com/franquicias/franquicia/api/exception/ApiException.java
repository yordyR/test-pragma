package com.franquicias.franquicia.api.exception;

/**
 * Excepciones de aplicación para manejo centralizado de errores.
 * Todas las excepciones heredan de RuntimeException para compatibilidad con
 * Reactor.
 */
public class ApiException extends RuntimeException {

  public ApiException(String message) {
    super(message);
  }

  public ApiException(String message, Throwable cause) {
    super(message, cause);
  }

  /**
   * Excepción para solicitudes inválidas (400 Bad Request).
   * Usar para: validación fallida, formato inválido, parámetros incorrectos.
   */
  public static class BadRequestException extends ApiException {
    public BadRequestException(String message) {
      super(message);
    }

    public BadRequestException(String message, Throwable cause) {
      super(message, cause);
    }
  }

  /**
   * Excepción para recursos no encontrados (404 Not Found).
   * Usar cuando un recurso solicitado no existe.
   */
  public static class NotFoundException extends ApiException {
    public NotFoundException(String message) {
      super(message);
    }
  }

  /**
   * Excepción para conflictos de integridad (409 Conflict).
   * Usar para: violaciones de constraints únicos, duplicados.
   */
  public static class ConflictException extends ApiException {
    public ConflictException(String message) {
      super(message);
    }

    public ConflictException(String message, Throwable cause) {
      super(message, cause);
    }
  }
}
