package com.company.productorder.mapper;

import com.company.productorder.dto.response.UserResponse;
import com.company.productorder.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().getName(),
                user.isEnabled()
        );
    }
}