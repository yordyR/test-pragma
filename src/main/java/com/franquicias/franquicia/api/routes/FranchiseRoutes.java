package com.franquicias.franquicia.api.routes;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.contentType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.franquicias.franquicia.api.handler.FranchiseHandler;

@Configuration
public class FranchiseRoutes {

  @Bean
  public RouterFunction<ServerResponse> franchiseRouter(FranchiseHandler franchiseHandler) {
    return RouterFunctions.route(POST("/franchises")
        .and(contentType(org.springframework.http.MediaType.APPLICATION_JSON)),
        franchiseHandler::create)
        .andRoute(PATCH("/franchises/{franchiseId}/name")
            .and(contentType(org.springframework.http.MediaType.APPLICATION_JSON)),
            franchiseHandler::updateName)
        .andRoute(GET("/franchises/{franchiseId}/branches/top-stock-products"),
            franchiseHandler::getTopStockProducts);
  }
}
