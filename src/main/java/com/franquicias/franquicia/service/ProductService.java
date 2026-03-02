package com.franquicias.franquicia.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.franquicias.franquicia.api.dto.IdResponse;
import com.franquicias.franquicia.api.exception.ApiException.NotFoundException;
import com.franquicias.franquicia.domain.model.Product;
import com.franquicias.franquicia.repository.BranchRepository;
import com.franquicias.franquicia.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class ProductService {

  private final ProductRepository productRepository;
  private final BranchRepository branchRepository;

  @Transactional
  public Mono<IdResponse> addProduct(UUID branchId, String name, Integer stock) {
    // 404 si no existe la sucursal (regla de negocio explícita)
    // Unicidad se deja a la BD (409 manejado por GlobalErrorHandler).
    return branchRepository.existsById(branchId)
        .flatMap(exists -> exists
            ? Mono.just(true)
            : Mono.error(new NotFoundException("No se encontró la sucursal con id '" + branchId + "'")))
        .then(Mono.defer(() -> {
          Product product = Product.builder()
              .id(UUID.randomUUID())
              .branchId(branchId)
              .name(name)
              .stock(stock)
              .createdAt(LocalDateTime.now())
              .updatedAt(LocalDateTime.now())
              .build();
          return productRepository.save(product);
        }))
        .map(saved -> IdResponse.builder().id(saved.getId()).build());
  }

  @Transactional
  public Mono<Void> deleteProduct(UUID branchId, UUID productId) {
    // 404 si no existe la sucursal. Luego DELETE condicionado (1 roundtrip) para
    // validar pertenencia.
    return branchRepository.existsById(branchId)
        .flatMap(branchExists -> branchExists
            ? Mono.just(true)
            : Mono.error(new NotFoundException("No se encontró la sucursal con id '" + branchId + "'")))
        .then(productRepository.deleteByIdAndBranchId(productId, branchId))
        .flatMap(rows -> {
          if (rows == 0) {
            return Mono.error(new NotFoundException(
                "No se encontró el producto con id '" + productId + "' en la sucursal '" + branchId + "'"));
          }
          return Mono.empty();
        });
  }

  @Transactional
  public Mono<IdResponse> updateProductStock(UUID productId, Integer newStock) {
    // UPDATE directo (1 roundtrip). Si rowsUpdated=0 => no existe (404).
    // Si hay violación de CHECK(stock>=0), se manejará como 400 por validación
    // (DTO) antes de llegar aquí.
    return productRepository.updateStockById(productId, newStock)
        .flatMap(rowsUpdated -> {
          if (rowsUpdated == 0) {
            return Mono.error(new NotFoundException("No se encontró el producto con id '" + productId + "'"));
          }
          return Mono.just(IdResponse.builder().id(productId).build());
        });
  }

  @Transactional
  public Mono<IdResponse> updateProductName(UUID productId, String name) {
    // UPDATE directo (1 roundtrip). Si rowsUpdated=0 => no existe (404).
    // Unicidad se deja a la BD (409 manejado por GlobalErrorHandler).
    return productRepository.updateName(productId, name)
        .flatMap(rowsUpdated -> {
          if (rowsUpdated == 0) {
            return Mono.error(new NotFoundException("No se encontró el producto con id '" + productId + "'"));
          }
          return Mono.just(IdResponse.builder().id(productId).build());
        });
  }
}
