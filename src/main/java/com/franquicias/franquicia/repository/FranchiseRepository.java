package com.franquicias.franquicia.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.franquicias.franquicia.domain.model.Franchise;

import reactor.core.publisher.Mono;

public interface FranchiseRepository extends ReactiveCrudRepository<Franchise, UUID> {

  @Query("SELECT * FROM franchise WHERE lower(name) = lower(:name)")
  Mono<Franchise> findByName(String name);

  @Query("SELECT EXISTS(SELECT 1 FROM franchise WHERE id = :id)")
  Mono<Boolean> existsById(UUID id);

  @Modifying
  @Query("UPDATE franchise SET name = :name, updated_at = CURRENT_TIMESTAMP, version = version + 1 WHERE id = :id")
  Mono<Integer> updateName(UUID id, String name);
}
