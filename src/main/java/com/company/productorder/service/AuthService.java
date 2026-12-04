package com.company.productorder.service;

import com.company.productorder.dto.request.LoginRequest;
import com.company.productorder.dto.request.RegisterRequest;
import com.company.productorder.dto.response.AuthResponse;
import com.company.productorder.dto.response.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}