package com.company.productorder.dto.response;

public record InventoryResponse(
        Long productId,
        String productName,
        int quantity
) {
}