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

@Table("branch")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Branch {

  @Id
  private UUID id;

  private UUID franchiseId;

  private String name;

  private LocalDateTime createdAt;

  private LocalDateTime updatedAt;

  @Version
  private Integer version;
}
