package com.franquicias.franquicia.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Table("product")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {

  @Id
  private UUID id;

  private UUID branchId;

  private String name;

  private Integer stock;

  private LocalDateTime createdAt;

  private LocalDateTime updatedAt;

  @Version
  private Integer version;
}
