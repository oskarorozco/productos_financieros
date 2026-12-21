package com.novatec.apisolicitudes.infrastructure.adapter.out.client;

import com.novatec.apisolicitudes.domain.exception.ServicioProductosNoDisponibleException;
import com.novatec.apisolicitudes.domain.model.Moneda;
import com.novatec.apisolicitudes.domain.model.ProductoCatalogoInfo;
import com.novatec.apisolicitudes.domain.port.out.ProductoCatalogoPort;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import jakarta.annotation.PreDestroy;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeoutException;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class ProductoHttpClientAdapter implements ProductoCatalogoPort {

    private static final String CORRELATION_HEADER = "X-Correlation-Id";
    private static final String MDC_KEY = "correlationId";

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    private final TimeLimiter timeLimiter;
    private final ExecutorService executorService;

    public ProductoHttpClientAdapter(
            @Value("${app.productos.base-url}") String baseUrl,
            @Value("${app.productos.resilience.connect-timeout-ms:1500}") long connectTimeoutMs,
            @Value("${app.productos.resilience.timeout-ms:2000}") long timeoutMs,
            @Value("${app.productos.resilience.retry-max-attempts:3}") int retryMaxAttempts,
            @Value("${app.productos.resilience.retry-wait-ms:300}") long retryWaitMs,
            @Value("${app.productos.resilience.failure-rate-threshold:50}") float failureRateThreshold,
            @Value("${app.productos.resilience.sliding-window-size:6}") int slidingWindowSize,
            @Value("${app.productos.resilience.minimum-number-of-calls:4}") int minimumNumberOfCalls,
            @Value("${app.productos.resilience.wait-duration-open-seconds:15}") long waitDurationOpenSeconds,
            @Value("${app.productos.resilience.permitted-calls-half-open:2}") int permittedCallsHalfOpen) {

        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(connectTimeoutMs))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .build();

        this.executorService = Executors.newVirtualThreadPerTaskExecutor();

        this.timeLimiter = TimeLimiter.of(
                "productos-timeout",
                TimeLimiterConfig.custom()
                        .timeoutDuration(Duration.ofMillis(timeoutMs))
                        .cancelRunningFuture(true)
                        .build()
        );

        this.circuitBreaker = CircuitBreaker.of(
                "productos-cb",
                CircuitBreakerConfig.custom()
                        .failureRateThreshold(failureRateThreshold)
                        .slidingWindowSize(slidingWindowSize)
                        .minimumNumberOfCalls(minimumNumberOfCalls)
                        .waitDurationInOpenState(Duration.ofSeconds(waitDurationOpenSeconds))
                        .permittedNumberOfCallsInHalfOpenState(permittedCallsHalfOpen)
                        .recordExceptions(RestClientException.class, TimeoutException.class)
                        .ignoreExceptions(HttpClientErrorException.NotFound.class)
                        .build()
        );

        this.retry = Retry.of(
                "productos-retry",
                RetryConfig.custom()
                        .maxAttempts(retryMaxAttempts)
                        .waitDuration(Duration.ofMillis(retryWaitMs))
                        .retryExceptions(RestClientException.class, TimeoutException.class)
                        .ignoreExceptions(CallNotPermittedException.class, HttpClientErrorException.NotFound.class)
                        .build()
        );
    }

    @Override
    public Optional<ProductoCatalogoInfo> consultarPorCodigo(String codigoProducto) {
        String correlationId = MDC.get(MDC_KEY);

        Callable<Optional<ProductoCatalogoInfo>> conTimeout = TimeLimiter.decorateFutureSupplier(
                timeLimiter,
                () -> CompletableFuture.supplyAsync(
                        () -> ejecutarConsultaHttp(codigoProducto, correlationId),
                        executorService
                )
        );
        Callable<Optional<ProductoCatalogoInfo>> conCircuitBreaker =
                CircuitBreaker.decorateCallable(circuitBreaker, conTimeout);
        Callable<Optional<ProductoCatalogoInfo>> conReintentos =
                Retry.decorateCallable(retry, conCircuitBreaker);

        try {
            return conReintentos.call();
        } catch (CallNotPermittedException ex) {
            throw new ServicioProductosNoDisponibleException(
                    "El circuito hacia el servicio de productos está abierto temporalmente. Intenta más tarde.",
                    ex
            );
        } catch (Exception ex) {
            throw new ServicioProductosNoDisponibleException(
                    "El servicio de productos no está disponible en este momento. Intenta nuevamente más tarde.",
                    ex
            );
        }
    }

    private Optional<ProductoCatalogoInfo> ejecutarConsultaHttp(String codigoProducto, String correlationId) {
        try {
            ProductoApiResponse body = restClient.get()
                    .uri("/api/v1/productos/{codigo}?soloActivos=false", codigoProducto)
                    .headers(headers -> {
                        if (correlationId != null && !correlationId.isBlank()) {
                            headers.set(CORRELATION_HEADER, correlationId);
                        }
                    })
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
        }
    }

    @PreDestroy
    public void cerrarExecutor() {
        executorService.shutdown();
    }

    private record ProductoApiResponse(
            String codigo,
            BigDecimal montoMinimoApertura,
            Moneda moneda,
            String estado
    ) {}
}
