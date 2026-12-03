package com.cosmocats.marketplace.domain.repository;

import com.cosmocats.marketplace.domain.model.Product;

import java.util.List;

public record ProductPage(List<Product> content, long totalElements) {
    public ProductPage {
        content = List.copyOf(content);
    }
}
