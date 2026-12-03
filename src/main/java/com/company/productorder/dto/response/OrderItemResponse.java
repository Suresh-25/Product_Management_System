package com.company.productorder.dto.response;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        String productName,
        int quantity,
        BigDecimal priceAtPurchase,
        BigDecimal lineTotal
) {
}