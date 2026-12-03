package com.company.productorder.dto.response;

import com.company.productorder.enums.RoleName;

public record AuthResponse(
        String token,
        String tokenType,
        String email,
        RoleName role
) {
}