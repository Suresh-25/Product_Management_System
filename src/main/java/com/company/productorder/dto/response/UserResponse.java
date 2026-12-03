package com.company.productorder.dto.response;

import com.company.productorder.enums.RoleName;

public record UserResponse(
        Long id,
        String name,
        String email,
        RoleName role,
        boolean enabled
) {
}