package com.franquicias.franquicia.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.franquicias.franquicia.domain.model.Branch;

import reactor.core.publisher.Mono;

public interface BranchRepository extends ReactiveCrudRepository<Branch, UUID> {

  @Query("SELECT EXISTS(SELECT 1 FROM branch WHERE franchise_id = :franchiseId AND lower(name) = lower(:name))")
  Mono<Boolean> existsByFranchiseIdAndName(UUID franchiseId, String name);

  @Query("SELECT EXISTS(SELECT 1 FROM branch WHERE id = :id)")
  Mono<Boolean> existsById(UUID id);

  @Modifying
  @Query("UPDATE branch SET name = :name, updated_at = CURRENT_TIMESTAMP, version = version + 1 WHERE id = :id")
  Mono<Integer> updateName(UUID id, String name);
}
