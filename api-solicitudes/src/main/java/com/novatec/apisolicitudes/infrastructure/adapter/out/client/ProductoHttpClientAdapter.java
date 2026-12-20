package com.novatec.apisolicitudes.infrastructure.adapter.out.client;

import com.novatec.apisolicitudes.domain.exception.ServicioProductosNoDisponibleException;
import com.novatec.apisolicitudes.domain.model.Moneda;
import com.novatec.apisolicitudes.domain.model.ProductoCatalogoInfo;
import com.novatec.apisolicitudes.domain.port.out.ProductoCatalogoPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Optional;

@Component
public class ProductoHttpClientAdapter implements ProductoCatalogoPort {
    private final RestClient restClient;

    public ProductoHttpClientAdapter(@Value("${app.productos.base-url}") String baseUrl) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(3))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(3));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();
    }

    @Override
    public Optional<ProductoCatalogoInfo> consultarPorCodigo(String codigoProducto) {
        try {
            ProductoApiResponse body = restClient.get()
                    .uri("/api/v1/productos/{codigo}?soloActivos=false", codigoProducto)
                    .retrieve()
                    .body(ProductoApiResponse.class);

            if (body == null) {
                return Optional.empty();
            }
            return Optional.of(new ProductoCatalogoInfo(
                    body.codigo(),
                    body.montoMinimoApertura(),
                    body.moneda(),
                    body.estado()
            ));
        } catch (HttpClientErrorException.NotFound ex) {
            return Optional.empty();
        } catch (RestClientException ex) {
            throw new ServicioProductosNoDisponibleException(
                    "El servicio de productos no está disponible en este momento. Intenta nuevamente más tarde.",
                    ex
            );
        }
    }

    private record ProductoApiResponse(
            String codigo,
            BigDecimal montoMinimoApertura,
            Moneda moneda,
            String estado
    ) {}
}
