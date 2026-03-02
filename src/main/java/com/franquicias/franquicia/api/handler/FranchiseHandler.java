package com.franquicias.franquicia.api.handler;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.franquicias.franquicia.api.dto.FranchiseRequest;
import com.franquicias.franquicia.api.dto.TopStockProductResponse;
import com.franquicias.franquicia.api.dto.UpdateNameRequest;
import com.franquicias.franquicia.api.exception.ApiException.BadRequestException;
import com.franquicias.franquicia.api.exception.RequestValidator;
import com.franquicias.franquicia.service.FranchiseService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class FranchiseHandler {

  private final FranchiseService franchiseService;
  private final RequestValidator requestValidator;

  public Mono<ServerResponse> create(ServerRequest request) {
    return request.bodyToMono(FranchiseRequest.class)
        .flatMap(requestValidator::validate)
        .flatMap(franchiseService::create)
        .flatMap(response -> ServerResponse.status(HttpStatus.CREATED)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(response));
  }

  public Mono<ServerResponse> updateName(ServerRequest request) {
    UUID franchiseId = parseUUID(request.pathVariable("franchiseId"), "franchiseId");

    return request.bodyToMono(UpdateNameRequest.class)
        .flatMap(requestValidator::validate)
        .flatMap(body -> franchiseService.updateFranchiseName(franchiseId, body.getName()))
        .flatMap(response -> ServerResponse.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(response));
  }

  public Mono<ServerResponse> getTopStockProducts(ServerRequest request) {
    UUID franchiseId = parseUUID(request.pathVariable("franchiseId"), "franchiseId");

    Flux<TopStockProductResponse> products = franchiseService.getTopStockProductsByFranchise(franchiseId);

    return ServerResponse.ok()
        .contentType(MediaType.APPLICATION_JSON)
        .body(products, TopStockProductResponse.class);
  }

  private UUID parseUUID(String value, String paramName) {
    try {
      return UUID.fromString(value);
    } catch (IllegalArgumentException e) {
      throw new BadRequestException("Formato de " + paramName + " inválido: " + value);
    }
  }
}
