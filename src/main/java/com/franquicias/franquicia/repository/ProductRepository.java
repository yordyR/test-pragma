package com.franquicias.franquicia.repository;

import java.util.UUID;

import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import com.franquicias.franquicia.domain.model.Product;

import reactor.core.publisher.Mono;

public interface ProductRepository extends ReactiveCrudRepository<Product, UUID> {

  @Query("SELECT EXISTS(SELECT 1 FROM product WHERE branch_id = :branchId AND lower(name) = lower(:name))")
  Mono<Boolean> existsByBranchIdAndName(UUID branchId, String name);

  @Query("SELECT EXISTS(SELECT 1 FROM product WHERE id = :id)")
  Mono<Boolean> existsById(UUID id);

  @Query("SELECT EXISTS(SELECT 1 FROM product WHERE id = :productId AND branch_id = :branchId)")
  Mono<Boolean> existsByIdAndBranchId(UUID productId, UUID branchId);

  @Modifying
  @Query("DELETE FROM product WHERE id = :productId AND branch_id = :branchId")
  Mono<Integer> deleteByIdAndBranchId(UUID productId, UUID branchId);

  @Modifying
  @Query("UPDATE product SET stock = :stock, updated_at = CURRENT_TIMESTAMP, version = version + 1 WHERE id = :id")
  Mono<Integer> updateStockById(UUID id, Integer stock);

  @Modifying
  @Query("UPDATE product SET name = :name, updated_at = CURRENT_TIMESTAMP, version = version + 1 WHERE id = :id")
  Mono<Integer> updateName(UUID id, String name);
}
