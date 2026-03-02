package com.franquicias.franquicia.api.exception;

import java.time.Instant;
import java.util.Map;

import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.r2dbc.spi.R2dbcException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 * Manejador global de errores para WebFlux Functional Endpoints.
 * Centraliza el manejo de excepciones y proporciona respuestas consistentes
 * siguiendo el formato Problem Details (RFC 7807).
 */
@Slf4j
@Component
@Order(-2) // Prioridad alta para ejecutarse antes que el DefaultErrorWebExceptionHandler
@RequiredArgsConstructor
public class GlobalErrorHandler implements WebExceptionHandler {

  private final ObjectMapper objectMapper;

  @Override
  public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
    ServerHttpResponse response = exchange.getResponse();
    response.getHeaders().setContentType(MediaType.APPLICATION_PROBLEM_JSON);

    String path = exchange.getRequest().getPath().value();
    String requestId = exchange.getRequest().getId();
    ErrorResponse errorResponse = mapExceptionToErrorResponse(ex, path, requestId);

    response.setStatusCode(HttpStatus.valueOf(errorResponse.status()));

    try {
      byte[] bytes = objectMapper.writeValueAsBytes(errorResponse.toMap());
      DataBuffer buffer = response.bufferFactory().wrap(bytes);
      return response.writeWith(Mono.just(buffer));
    } catch (JsonProcessingException e) {
      log.error("Error al serializar respuesta de error", e);
      // Fallback a respuesta simple
      String fallbackJson = String.format(
          "{\"status\":%d,\"title\":\"%s\",\"detail\":\"%s\",\"timestamp\":\"%s\"}",
          errorResponse.status(),
          errorResponse.title(),
          errorResponse.detail(),
          errorResponse.timestamp());
      byte[] bytes = fallbackJson.getBytes(java.nio.charset.StandardCharsets.UTF_8);
      DataBuffer buffer = response.bufferFactory().wrap(bytes);
      return response.writeWith(Mono.just(buffer));
    }
  }

  private ErrorResponse mapExceptionToErrorResponse(Throwable ex, String path, String requestId) {
    // Excepciones de aplicación
    if (ex instanceof ApiException.BadRequestException) {
      return ErrorResponse.badRequest(ex.getMessage(), path, requestId);
    }

    if (ex instanceof ApiException.NotFoundException) {
      return ErrorResponse.notFound(ex.getMessage(), path, requestId);
    }

    if (ex instanceof ApiException.ConflictException) {
      return ErrorResponse.conflict(ex.getMessage(), path, requestId);
    }

    // Excepciones de Spring WebFlux
    if (ex instanceof org.springframework.web.server.ServerWebInputException) {
      return ErrorResponse.badRequest(
          ex.getMessage() != null ? ex.getMessage() : "Solicitud inválida", path, requestId);
    }

    if (ex instanceof ResponseStatusException rse) {
      return ErrorResponse.of(rse.getStatusCode().value(), rse.getReason(), path, requestId);
    }

    // Excepciones de base de datos: mapear por SQLState (PostgreSQL)
    // 23505 = unique_violation -> 409
    // 23503 = foreign_key_violation -> 404 (recurso relacionado inexistente)
    if (ex instanceof DataIntegrityViolationException) {
      String sqlState = findSqlState(ex);
      if ("23505".equals(sqlState)) {
        return ErrorResponse.conflict(extractConflictMessage(ex.getMessage()), path, requestId);
      }
      if ("23503".equals(sqlState)) {
        return ErrorResponse.notFound("El recurso relacionado no existe", path, requestId);
      }
      return ErrorResponse.conflict("Conflicto de integridad de datos", path, requestId);
    }

    // R2DBC exceptions - detectar unique constraint por SQLState
    if (ex instanceof R2dbcException r2dbcEx) {
      String sqlState = r2dbcEx.getSqlState();
      // PostgreSQL: 23505 = unique_violation
      if ("23505".equals(sqlState)) {
        return ErrorResponse.conflict(extractConflictMessage(ex.getMessage()), path, requestId);
      }
      // PostgreSQL: 23503 = foreign_key_violation
      if ("23503".equals(sqlState)) {
        return ErrorResponse.notFound("El recurso relacionado no existe", path, requestId);
      }
    }

    // Detectar unique constraint por mensaje (fallback)
    if (ex instanceof org.springframework.r2dbc.BadSqlGrammarException
        || ex instanceof org.springframework.dao.DataAccessException) {
      String message = ex.getMessage();
      if (message != null && (message.contains("unique constraint")
          || message.contains("uk_")
          || message.contains("duplicate key")
          || message.contains("23505"))) {
        return ErrorResponse.conflict(extractConflictMessage(message), path, requestId);
      }
    }

    if (ex instanceof IllegalArgumentException) {
      String message = ex.getMessage();
      return ErrorResponse.badRequest(message != null ? message : "Parámetro inválido", path, requestId);
    }

    // NumberFormatException y errores de formato UUID
    if (ex instanceof NumberFormatException
        || (ex instanceof IllegalArgumentException && ex.getMessage() != null
            && ex.getMessage().contains("Invalid UUID"))) {
      return ErrorResponse.badRequest("Formato de ID inválido", path, requestId);
    }

    // Error no controlado - 500
    log.error("Error no manejado en: {}", path, ex);
    return ErrorResponse.internalServerError(path, requestId);
  }

  private String findSqlState(Throwable ex) {
    Throwable current = ex;
    while (current != null) {
      if (current instanceof R2dbcException r2dbc) {
        return r2dbc.getSqlState();
      }
      current = current.getCause();
    }
    return null;
  }

  private String extractConflictMessage(String message) {
    if (message == null) {
      return "Ya existe un recurso con estos valores";
    }
    // Nuevos índices case-insensitive
    if (message.contains("uk_franchise_name_lower") || message.contains("uk_franchise_name")
        || message.contains("franchise_name_key")) {
      return "Ya existe una franquicia con este nombre";
    }
    if (message.contains("uk_branch_franchise_name_lower") || message.contains("uk_branch_franchise_name")) {
      return "Ya existe una sucursal con este nombre en esta franquicia";
    }
    if (message.contains("uk_product_branch_name_lower") || message.contains("uk_product_branch_name")) {
      return "Ya existe un producto con este nombre en esta sucursal";
    }
    return "Ya existe un recurso con estos valores";
  }

  /**
   * Record para representar la respuesta de error
   */
  private record ErrorResponse(
      int status,
      String title,
      String detail,
      String path,
      String timestamp,
      String requestId) {

    static ErrorResponse badRequest(String detail, String path, String requestId) {
      return new ErrorResponse(400, "Bad Request", detail, path, Instant.now().toString(), requestId);
    }

    static ErrorResponse notFound(String detail, String path, String requestId) {
      return new ErrorResponse(404, "Not Found", detail, path, Instant.now().toString(), requestId);
    }

    static ErrorResponse conflict(String detail, String path, String requestId) {
      return new ErrorResponse(409, "Conflict", detail, path, Instant.now().toString(), requestId);
    }

    static ErrorResponse internalServerError(String path, String requestId) {
      return new ErrorResponse(500, "Internal Server Error",
          "Error interno del servidor", path, Instant.now().toString(), requestId);
    }

    static ErrorResponse of(int status, String detail, String path, String requestId) {
      String title = switch (status) {
        case 400 -> "Bad Request";
        case 404 -> "Not Found";
        case 409 -> "Conflict";
        default -> "Error";
      };
      return new ErrorResponse(status, title, detail != null ? detail : "Error", path,
          Instant.now().toString(), requestId);
    }

    Map<String, Object> toMap() {
      return Map.of(
          "type", "about:blank",
          "status", status,
          "title", title,
          "detail", detail,
          "path", path,
          "timestamp", timestamp,
          "requestId", requestId);
    }
  }
}
