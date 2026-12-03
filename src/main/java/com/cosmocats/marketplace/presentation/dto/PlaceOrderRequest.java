package com.cosmocats.marketplace.presentation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record PlaceOrderRequest(
        @NotEmpty(message = "Order must contain at least one item")
        List<@Valid @NotNull(message = "Item must not be null") Item> items,

        @NotEmpty(message = "At least one space cat name is required")
        List<@NotBlank(message = "Cat name must not be blank") String> spaceCats) {

    public record Item(
            @NotNull(message = "Product ID is required")
            UUID productId,

            @NotBlank(message = "Product name must not be blank")
            String productName,

            @Positive(message = "Quantity must be positive")
            int quantity,

            @NotNull(message = "Unit price is required")
            @DecimalMin(value = "0.01", message = "Unit price must be greater than 0")
            BigDecimal unitPrice) {
    }
}
