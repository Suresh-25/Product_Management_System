package com.company.productorder.dto.response;

public record CartIssueResponse(
        Long productId,
        String productName,
        String message
) {
}