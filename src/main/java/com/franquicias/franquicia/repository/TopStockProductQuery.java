package com.franquicias.franquicia.repository;

import java.util.UUID;

import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;

import com.franquicias.franquicia.api.dto.TopStockProductResponse;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;

@Repository
@RequiredArgsConstructor
public class TopStockProductQuery {

  private final DatabaseClient databaseClient;

  public Flux<TopStockProductResponse> findTopStockProductsByFranchiseId(UUID franchiseId) {
    String sql = """
        SELECT DISTINCT ON (b.id)
          b.id   AS branch_id,
          b.name AS branch_name,
          p.id   AS product_id,
          p.name AS product_name,
          p.stock AS stock
        FROM branch b
        JOIN product p ON p.branch_id = b.id
        WHERE b.franchise_id = :franchiseId
        ORDER BY b.id, p.stock DESC, p.name ASC
        """;

    return databaseClient.sql(sql)
        .bind("franchiseId", franchiseId)
        .map((row, metadata) -> TopStockProductResponse.builder()
            .branchId(row.get("branch_id", UUID.class))
            .branchName(row.get("branch_name", String.class))
            .productId(row.get("product_id", UUID.class))
            .productName(row.get("product_name", String.class))
            .stock(row.get("stock", Integer.class))
            .build())
        .all();
  }
}
