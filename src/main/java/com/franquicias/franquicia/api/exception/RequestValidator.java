package com.franquicias.franquicia.api.exception;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.franquicias.franquicia.api.exception.ApiException.BadRequestException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

/**
 * Helper reutilizable para validación de DTOs usando Bean Validation.
 * Centraliza la lógica de validación y lanza BadRequestException si hay
 * violaciones.
 */
@Component
@RequiredArgsConstructor
public class RequestValidator {

  private final Validator validator;

  /**
   * Valida un objeto usando Bean Validation.
   * Si hay violaciones, lanza BadRequestException con detalles.
   *
   * @param body Objeto a validar
   * @param <T>  Tipo del objeto
   * @return Mono con el objeto validado
   * @throws BadRequestException si hay violaciones de validación
   */
  public <T> Mono<T> validate(T body) {
    Set<ConstraintViolation<T>> violations = validator.validate(body);
    if (!violations.isEmpty()) {
      String errors = violations.stream()
          .map(v -> v.getPropertyPath() + ": " + v.getMessage())
          .collect(Collectors.joining(", "));
      return Mono.error(new BadRequestException("Error de validación: " + errors));
    }
    return Mono.just(body);
  }
}
