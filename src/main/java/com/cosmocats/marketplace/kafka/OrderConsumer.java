package com.cosmocats.marketplace.kafka;

import com.cosmocats.marketplace.infrastructure.persistence.entity.PlacedOrderEntity;
import com.cosmocats.marketplace.infrastructure.persistence.entity.PlacedOrderItem;
import com.cosmocats.marketplace.infrastructure.persistence.repository.PlacedOrderRepository;
import com.cosmocats.marketplace.kafka.avro.OrderPlaced;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Component
public class OrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);

    private final PlacedOrderRepository repository;

    public OrderConsumer(PlacedOrderRepository repository) {
        this.repository = repository;
    }

    @KafkaListener(topics = KafkaTopicConfig.ORDER_PLACED_TOPIC)
    public void consumeOrder(OrderPlaced event) {
        if (repository.existsById(event.getOrderId())) {
            log.warn("Order {} already stored, skipping duplicate", event.getOrderId());
            return;
        }

        List<PlacedOrderItem> items = event.getItems().stream()
                .map(i -> new PlacedOrderItem(
                        i.getProductId(),
                        i.getProductName(),
                        i.getQuantity(),
                        new BigDecimal(i.getUnitPrice())))
                .toList();

        PlacedOrderEntity entity = new PlacedOrderEntity(
                event.getOrderId(),
                new BigDecimal(event.getTotalAmount()),
                String.join(", ", event.getSpaceCats()),
                Instant.ofEpochMilli(event.getPlacedAt()),
                items);

        repository.save(entity);
        log.info("Order {} stored ({} items)", event.getOrderId(), items.size());
    }
}
