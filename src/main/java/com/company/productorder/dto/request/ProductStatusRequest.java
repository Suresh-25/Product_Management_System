package com.company.productorder.dto.request;

import jakarta.validation.constraints.NotNull;

public record ProductStatusRequest(
        @NotNull(message = "Active flag is required")
        Boolean active
) {
}