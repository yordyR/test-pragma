package com.franquicias.franquicia.api.routes;

import static org.springframework.web.reactive.function.server.RequestPredicates.PATCH;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RequestPredicates.contentType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.franquicias.franquicia.api.handler.BranchHandler;

@Configuration
public class BranchRoutes {

  @Bean
  public RouterFunction<ServerResponse> branchRouter(BranchHandler branchHandler) {
    return RouterFunctions.route(POST("/franchises/{franchiseId}/branches")
        .and(contentType(org.springframework.http.MediaType.APPLICATION_JSON)),
        branchHandler::addBranch)
        .andRoute(PATCH("/branches/{branchId}/name")
            .and(contentType(org.springframework.http.MediaType.APPLICATION_JSON)),
            branchHandler::updateName);
  }
}
