package com.company.productorder.dto.request;

import com.company.productorder.enums.RoleName;
import jakarta.validation.constraints.NotNull;

public record UpdateRoleRequest(
        @NotNull(message = "Role is required")
        RoleName role
) {
}