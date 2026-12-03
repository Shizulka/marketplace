package com.cosmocats.marketplace.infrastructure.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Замовлення, отримане з Kafka (подія order-placed). */
@Entity
@Table(name = "placed_orders")
public class PlacedOrderEntity {

    @Id
    @Column(name = "order_id", length = 36)
    private String orderId;

    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "space_cats", nullable = false, length = 500)
    private String spaceCats;

    @Column(name = "placed_at", nullable = false)
    private Instant placedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "placed_order_items", joinColumns = @JoinColumn(name = "order_id"))
    private List<PlacedOrderItem> items = new ArrayList<>();

    protected PlacedOrderEntity() {
    }

    public PlacedOrderEntity(String orderId, BigDecimal totalAmount, String spaceCats,
                             Instant placedAt, List<PlacedOrderItem> items) {
        this.orderId = orderId;
        this.totalAmount = totalAmount;
        this.spaceCats = spaceCats;
        this.placedAt = placedAt;
        this.items = new ArrayList<>(items);
    }

    public String getOrderId() { return orderId; }

    public BigDecimal getTotalAmount() { return totalAmount; }

    public String getSpaceCats() { return spaceCats; }

    public Instant getPlacedAt() { return placedAt; }

    public List<PlacedOrderItem> getItems() { return items; }
}
