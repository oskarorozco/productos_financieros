package com.novatec.apiproductos.infrastructure.adapter.out.messaging;

import com.novatec.apiproductos.domain.port.out.ProductoEventPublisherPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.kafka.core.KafkaTemplate;

@Component
public class ProductoKafkaEventPublisher implements ProductoEventPublisherPort {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topicProductoDesactivado;

    public ProductoKafkaEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topic.producto-desactivado}") String topicProductoDesactivado) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicProductoDesactivado = topicProductoDesactivado;
    }

    @Override
    public void publicarProductoDesactivado(String codigo) {
        kafkaTemplate.send(topicProductoDesactivado, codigo, codigo);
    }
}
