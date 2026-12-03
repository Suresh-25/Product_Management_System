package com.company.productorder.exception;

public class InsufficientInventoryException extends RuntimeException {

    private final Long productId;
    private final int requested;
    private final int available;

    public InsufficientInventoryException(Long productId, String productName, int requested, int available) {
        super("Insufficient stock for '" + productName + "'. Requested: " + requested + ", available: " + available);
        this.productId = productId;
        this.requested = requested;
        this.available = available;
    }

    public Long getProductId() {
        return productId;
    }

    public int getRequested() {
        return requested;
    }

    public int getAvailable() {
        return available;
    }
}