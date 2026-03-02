package com.franquicias.franquicia.api.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TopStockProductResponse {

  private UUID branchId;
  private String branchName;
  private UUID productId;
  private String productName;
  private Integer stock;
}
