package com.franquicias.franquicia.api.routes;

import static org.springframework.web.reactive.function.server.RequestPredicates.DELETE;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.contentType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.franquicias.franquicia.api.handler.ProductHandler;

@Configuration
public class ProductRoutes {

  @Bean
  public RouterFunction<ServerResponse> productRouter(ProductHandler productHandler) {
    return RouterFunctions.route(POST("/branches/{branchId}/products")
        .and(contentType(org.springframework.http.MediaType.APPLICATION_JSON)),
        productHandler::addProduct)
        .andRoute(DELETE("/branches/{branchId}/products/{productId}"),
            productHandler::deleteProduct)
        .andRoute(PATCH("/products/{productId}/stock")
            .and(contentType(org.springframework.http.MediaType.APPLICATION_JSON)),
            productHandler::updateStock)
        .andRoute(PATCH("/products/{productId}/name")
            .and(contentType(org.springframework.http.MediaType.APPLICATION_JSON)),
            productHandler::updateName);
  }
}
