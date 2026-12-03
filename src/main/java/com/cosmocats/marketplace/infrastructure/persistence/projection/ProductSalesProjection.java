package com.cosmocats.marketplace.infrastructure.persistence.projection;

import java.util.UUID;


public interface ProductSalesProjection {

    UUID getProductId();

    String getProductName();

    Long getTotalQuantity();
}
