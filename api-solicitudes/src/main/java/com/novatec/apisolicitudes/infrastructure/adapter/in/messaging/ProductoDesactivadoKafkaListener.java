package com.novatec.apisolicitudes.infrastructure.adapter.in.messaging;

import com.novatec.apisolicitudes.domain.port.in.SolicitudUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductoDesactivadoKafkaListener {
    private final SolicitudUseCase solicitudUseCase;

    @KafkaListener(
            topics = "${app.kafka.topic.producto-desactivado}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void onProductoDesactivado(String codigoProducto) {
        if (codigoProducto != null && !codigoProducto.isBlank()) {
            solicitudUseCase.rechazarPendientesPorProductoDesactivado(codigoProducto);
        }
    }
}
