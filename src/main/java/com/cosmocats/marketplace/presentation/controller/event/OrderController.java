package com.cosmocats.marketplace.presentation.controller.event;

import com.cosmocats.marketplace.kafka.OrderProducer;
import com.cosmocats.marketplace.kafka.avro.OrderLineItem;
import com.cosmocats.marketplace.kafka.avro.OrderPlaced;
import com.cosmocats.marketplace.presentation.dto.PlaceOrderRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Лабораторна 4: тригер події order-placed.
 * Явне ім'я біна потрібне, бо в проєкті вже є presentation.controller.OrderController (/api/orders).
 */
@RestController("orderEventController")
@RequestMapping("/api/order-events")
public class OrderController {

    private final OrderProducer orderProducer;

    public OrderController(OrderProducer orderProducer) {
        this.orderProducer = orderProducer;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
        List<OrderLineItem> items = request.items().stream()
                .map(i -> OrderLineItem.newBuilder()
                        .setProductId(i.productId().toString())
                        .setProductName(i.productName())
                        .setQuantity(i.quantity())
                        .setUnitPrice(i.unitPrice().setScale(2, RoundingMode.HALF_UP).toPlainString())
                        .build())
                .toList();

        BigDecimal total = request.items().stream()
                .map(i -> i.unitPrice().multiply(BigDecimal.valueOf(i.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        String orderId = UUID.randomUUID().toString();
        OrderPlaced event = OrderPlaced.newBuilder()
                .setOrderId(orderId)
                .setItems(items)
                .setTotalAmount(total.toPlainString())
                .setSpaceCats(request.spaceCats())
                .setPlacedAt(Instant.now().toEpochMilli())
                .build();

        orderProducer.sendOrder(event);

        // 202: подію прийнято до відправки, споживач збереже замовлення асинхронно
        return ResponseEntity.accepted().body(Map.of("orderId", orderId));
    }
}
