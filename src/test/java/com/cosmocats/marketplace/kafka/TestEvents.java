package com.cosmocats.marketplace.kafka;

import com.cosmocats.marketplace.kafka.avro.OrderLineItem;
import com.cosmocats.marketplace.kafka.avro.OrderPlaced;

import java.util.List;
import java.util.UUID;

final class TestEvents {

    private TestEvents() {
    }

    static OrderPlaced order(String orderId) {
        return OrderPlaced.newBuilder()
                .setOrderId(orderId)
                .setItems(List.of(
                        OrderLineItem.newBuilder()
                                .setProductId(UUID.randomUUID().toString())
                                .setProductName("Laser pointer")
                                .setQuantity(2)
                                .setUnitPrice("10.50")
                                .build()))
                .setTotalAmount("21.00")
                .setSpaceCats(List.of("Murzik", "Luna"))
                .setPlacedAt(1_700_000_000_000L)
                .build();
    }
}
