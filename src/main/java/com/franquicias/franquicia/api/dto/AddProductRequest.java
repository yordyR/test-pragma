package com.franquicias.franquicia.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddProductRequest {

  @NotBlank(message = "El nombre es requerido")
  @Size(max = 120, message = "El nombre no debe exceder 120 caracteres")
  private String name;

  @Min(value = 0, message = "El stock debe ser mayor o igual a 0")
  private Integer stock;
}
