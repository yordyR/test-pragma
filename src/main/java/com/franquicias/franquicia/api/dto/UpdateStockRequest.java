package com.franquicias.franquicia.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStockRequest {

  @NotNull(message = "El stock es requerido")
  @Min(value = 0, message = "El stock debe ser mayor o igual a 0")
  private Integer stock;
}
