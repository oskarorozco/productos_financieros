package com.novatec.apigateway.config;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.rewritePath;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.function.RequestPredicate;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class GatewayRoutesConfig {

    private static ServerRequest copiarHeaders(ServerRequest req) {
        Object auth = req.servletRequest().getAttribute("resolvedAuth");
        Object corr = req.servletRequest().getAttribute("resolvedCorrelationId");
        ServerRequest.Builder builder = ServerRequest.from(req);
        if (auth instanceof String authStr && !authStr.isBlank()) {
            builder.header(HttpHeaders.AUTHORIZATION, authStr);
        }
        if (corr instanceof String corrStr && !corrStr.isBlank()) {
            builder.header("X-Correlation-Id", corrStr);
        }
        return builder.build();
    }

    @Bean
    public RouterFunction<ServerResponse> productosRoute(
            @Value("${APP_PRODUCTOS_BASE_URL}") String productosBaseUrl) {
        RequestPredicate pred = path("/api/v1/productos").or(path("/api/v1/productos/**"));
        return route("productos-route")
                .route(pred, http())
                .before(uri(URI.create(productosBaseUrl)))
                .before((ServerRequest req) -> copiarHeaders(req))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> solicitudesRoute(
            @Value("${APP_SOLICITUDES_BASE_URL}") String solicitudesBaseUrl) {
        RequestPredicate pred = path("/api/v1/solicitudes").or(path("/api/v1/solicitudes/**"));
        return route("solicitudes-route")
                .route(pred, http())
                .before(uri(URI.create(solicitudesBaseUrl)))
                .before((ServerRequest req) -> copiarHeaders(req))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> productosSwaggerRoute(
            @Value("${APP_PRODUCTOS_BASE_URL}") String productosBaseUrl) {
        return route("productos-swagger")
                .route(path("/docs/productos/**"), http())
                .before(uri(URI.create(productosBaseUrl)))
                .before(rewritePath("/docs/productos/(?<segment>.*)", "/${segment}"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> solicitudesSwaggerRoute(
            @Value("${APP_SOLICITUDES_BASE_URL}") String solicitudesBaseUrl) {
        return route("solicitudes-swagger")
                .route(path("/docs/solicitudes/**"), http())
                .before(uri(URI.create(solicitudesBaseUrl)))
                .before(rewritePath("/docs/solicitudes/(?<segment>.*)", "/${segment}"))
                .build();
    }
}
