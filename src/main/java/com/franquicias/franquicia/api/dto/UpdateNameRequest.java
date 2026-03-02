package com.franquicias.franquicia.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateNameRequest {

  @NotBlank(message = "El nombre es requerido")
  @Size(max = 120, message = "El nombre no debe exceder 120 caracteres")
  private String name;
}
