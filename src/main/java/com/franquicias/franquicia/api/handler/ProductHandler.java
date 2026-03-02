package com.franquicias.franquicia.api.handler;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.franquicias.franquicia.api.dto.AddProductRequest;
import com.franquicias.franquicia.api.dto.UpdateNameRequest;
import com.franquicias.franquicia.api.dto.UpdateStockRequest;
import com.franquicias.franquicia.api.exception.ApiException.BadRequestException;
import com.franquicias.franquicia.api.exception.RequestValidator;
import com.franquicias.franquicia.service.ProductService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProductHandler {

  private final ProductService productService;
  private final RequestValidator requestValidator;

  public Mono<ServerResponse> addProduct(ServerRequest request) {
    UUID branchId = parseUUID(request.pathVariable("branchId"), "branchId");

    return request.bodyToMono(AddProductRequest.class)
        .flatMap(requestValidator::validate)
        .flatMap(body -> productService.addProduct(branchId, body.getName(), body.getStock()))
        .flatMap(response -> ServerResponse.status(HttpStatus.CREATED)
            .contentType(MediaType.APPLICATION_JSON)
            .header("Location", "/products/" + response.getId())
            .bodyValue(response));
  }

  public Mono<ServerResponse> deleteProduct(ServerRequest request) {
    UUID branchId = parseUUID(request.pathVariable("branchId"), "branchId");
    UUID productId = parseUUID(request.pathVariable("productId"), "productId");

    return productService.deleteProduct(branchId, productId)
        .then(ServerResponse.noContent().build());
  }

  public Mono<ServerResponse> updateStock(ServerRequest request) {
    UUID productId = parseUUID(request.pathVariable("productId"), "productId");

    return request.bodyToMono(UpdateStockRequest.class)
        .flatMap(requestValidator::validate)
        .flatMap(body -> productService.updateProductStock(productId, body.getStock()))
        .flatMap(response -> ServerResponse.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(response));
  }

  public Mono<ServerResponse> updateName(ServerRequest request) {
    UUID productId = parseUUID(request.pathVariable("productId"), "productId");

    return request.bodyToMono(UpdateNameRequest.class)
        .flatMap(requestValidator::validate)
        .flatMap(body -> productService.updateProductName(productId, body.getName()))
        .flatMap(response -> ServerResponse.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(response));
  }

  private UUID parseUUID(String value, String paramName) {
    try {
      return UUID.fromString(value);
    } catch (IllegalArgumentException e) {
      throw new BadRequestException("Formato de " + paramName + " inválido: " + value);
    }
  }
}
