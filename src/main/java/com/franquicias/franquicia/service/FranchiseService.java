package com.franquicias.franquicia.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.franquicias.franquicia.api.dto.FranchiseRequest;
import com.franquicias.franquicia.api.dto.FranchiseResponse;
import com.franquicias.franquicia.api.dto.IdResponse;
import com.franquicias.franquicia.api.dto.TopStockProductResponse;
import com.franquicias.franquicia.api.exception.ApiException.NotFoundException;
import com.franquicias.franquicia.domain.model.Franchise;
import com.franquicias.franquicia.repository.FranchiseRepository;
import com.franquicias.franquicia.repository.TopStockProductQuery;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class FranchiseService {

  private final FranchiseRepository franchiseRepository;
  private final TopStockProductQuery topStockProductQuery;

  @Transactional
  public Mono<FranchiseResponse> create(FranchiseRequest request) {
    return Mono.defer(() -> {
      Franchise franchise = Franchise.builder()
          .id(UUID.randomUUID())
          .name(request.getName())
          .createdAt(LocalDateTime.now())
          .updatedAt(LocalDateTime.now())
          .build();
      return franchiseRepository.save(franchise)
          .map(saved -> FranchiseResponse.builder()
              .id(saved.getId())
              .build());
    });
  }

  @Transactional
  public Mono<IdResponse> updateFranchiseName(UUID franchiseId, String name) {
    return franchiseRepository.updateName(franchiseId, name)
        .flatMap(rowsUpdated -> {
          if (rowsUpdated == 0) {
            return Mono.error(new NotFoundException("No se encontró la franquicia con id '" + franchiseId + "'"));
          }
          return Mono.just(IdResponse.builder().id(franchiseId).build());
        });
  }

  public Flux<TopStockProductResponse> getTopStockProductsByFranchise(UUID franchiseId) {
    return franchiseRepository.existsById(franchiseId)
        .flatMapMany(exists -> {
          if (!exists) {
            return Flux.error(new NotFoundException("No se encontró la franquicia con id '" + franchiseId + "'"));
          }
          return topStockProductQuery.findTopStockProductsByFranchiseId(franchiseId);
        });
  }
}
