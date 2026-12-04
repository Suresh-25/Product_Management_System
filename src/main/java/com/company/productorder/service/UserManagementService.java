package com.company.productorder.service;

import com.company.productorder.dto.request.CreateUserRequest;
import com.company.productorder.dto.request.UpdateRoleRequest;
import com.company.productorder.dto.request.UpdateUserStatusRequest;
import com.company.productorder.dto.response.PageResponse;
import com.company.productorder.dto.response.UserResponse;
import com.company.productorder.enums.RoleName;

import java.util.List;

public interface UserManagementService {

    PageResponse<UserResponse> getAll(int page, int size);

    UserResponse getById(Long id);

    UserResponse create(CreateUserRequest request);

    UserResponse updateRole(Long actingUserId, Long id, UpdateRoleRequest request);

    UserResponse updateStatus(Long actingUserId, Long id, UpdateUserStatusRequest request);

    List<RoleName> getRoles();
}