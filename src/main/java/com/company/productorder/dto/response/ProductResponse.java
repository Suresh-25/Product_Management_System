package com.company.productorder.dto.response;

import java.math.BigDecimal;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        boolean active,
        Long categoryId,
        String categoryName,
        int availableQuantity
) {
}