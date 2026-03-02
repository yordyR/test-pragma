package com.franquicias.franquicia.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.franquicias.franquicia.api.dto.IdResponse;
import com.franquicias.franquicia.api.exception.ApiException.NotFoundException;
import com.franquicias.franquicia.domain.model.Branch;
import com.franquicias.franquicia.repository.BranchRepository;
import com.franquicias.franquicia.repository.FranchiseRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class BranchService {

  private final BranchRepository branchRepository;
  private final FranchiseRepository franchiseRepository;

  @Transactional
  public Mono<IdResponse> addBranch(UUID franchiseId, String name) {
    return franchiseRepository.existsById(franchiseId)
        .flatMap(exists -> exists
            ? Mono.just(true)
            : Mono.error(new NotFoundException("No se encontró la franquicia con id '" + franchiseId + "'")))
        .then(Mono.defer(() -> {
          Branch branch = Branch.builder()
              .id(UUID.randomUUID())
              .franchiseId(franchiseId)
              .name(name)
              .createdAt(LocalDateTime.now())
              .updatedAt(LocalDateTime.now())
              .build();
          return branchRepository.save(branch);
        }))
        .map(saved -> IdResponse.builder().id(saved.getId()).build());
  }

  @Transactional
  public Mono<IdResponse> updateBranchName(UUID branchId, String name) {
    return branchRepository.updateName(branchId, name)
        .flatMap(rowsUpdated -> {
          if (rowsUpdated == 0) {
            return Mono.error(new NotFoundException("No se encontró la sucursal con id '" + branchId + "'"));
          }
          return Mono.just(IdResponse.builder().id(branchId).build());
        });
  }
}
