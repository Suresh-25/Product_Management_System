package com.company.productorder.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record InventoryAdjustRequest(
        @NotNull(message = "Delta is required")
        @Min(value = -100000, message = "Delta must be at least -100000")
        @Max(value = 100000, message = "Delta must be at most 100000")
        Integer delta
) {
}