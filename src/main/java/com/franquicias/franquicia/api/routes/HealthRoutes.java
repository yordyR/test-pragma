package com.franquicias.franquicia.api.routes;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

import com.franquicias.franquicia.api.handler.HealthHandler;

@Configuration
public class HealthRoutes {

  @Bean
  public RouterFunction<ServerResponse> healthRouter(HealthHandler healthHandler) {
    return RouterFunctions.route(GET("/health"), healthHandler::health);
  }
}
