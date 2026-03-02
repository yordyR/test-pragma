package com.franquicias.franquicia.api.handler;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.franquicias.franquicia.api.dto.AddBranchRequest;
import com.franquicias.franquicia.api.dto.UpdateNameRequest;
import com.franquicias.franquicia.api.exception.ApiException.BadRequestException;
import com.franquicias.franquicia.api.exception.RequestValidator;
import com.franquicias.franquicia.service.BranchService;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class BranchHandler {

  private final BranchService branchService;
  private final RequestValidator requestValidator;

  public Mono<ServerResponse> addBranch(ServerRequest request) {
    UUID franchiseId = parseUUID(request.pathVariable("franchiseId"), "franchiseId");

    return request.bodyToMono(AddBranchRequest.class)
        .flatMap(requestValidator::validate)
        .flatMap(body -> branchService.addBranch(franchiseId, body.getName()))
        .flatMap(response -> ServerResponse.status(HttpStatus.CREATED)
            .contentType(MediaType.APPLICATION_JSON)
            .header("Location", "/branches/" + response.getId())
            .bodyValue(response));
  }

  public Mono<ServerResponse> updateName(ServerRequest request) {
    UUID branchId = parseUUID(request.pathVariable("branchId"), "branchId");

    return request.bodyToMono(UpdateNameRequest.class)
        .flatMap(requestValidator::validate)
        .flatMap(body -> branchService.updateBranchName(branchId, body.getName()))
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
