package com.company.productorder.service.impl;

import com.company.productorder.dto.request.CreateUserRequest;
import com.company.productorder.dto.request.UpdateRoleRequest;
import com.company.productorder.dto.request.UpdateUserStatusRequest;
import com.company.productorder.dto.response.PageResponse;
import com.company.productorder.dto.response.UserResponse;
import com.company.productorder.entity.Role;
import com.company.productorder.entity.User;
import com.company.productorder.enums.RoleName;
import com.company.productorder.exception.BadRequestException;
import com.company.productorder.exception.DuplicateResourceException;
import com.company.productorder.exception.ResourceNotFoundException;
import com.company.productorder.mapper.UserMapper;
import com.company.productorder.repository.RoleRepository;
import com.company.productorder.repository.UserRepository;
import com.company.productorder.service.UserManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserManagementServiceImpl implements UserManagementService {

    private static final int MAX_PAGE_SIZE = 100;

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAll(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("Page index must not be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        Page<User> result = userRepository.findAll(PageRequest.of(page, size, Sort.by("id")));
        List<UserResponse> content = result.getContent().stream().map(userMapper::toResponse).toList();
        return new PageResponse<>(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return userMapper.toResponse(find(id));
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered");
        }
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        user.setRole(findRole(request.role()));
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse updateRole(Long actingUserId, Long id, UpdateRoleRequest request) {
        if (actingUserId.equals(id)) {
            throw new BadRequestException("You cannot change your own role");
        }
        User user = find(id);
        user.setRole(findRole(request.role()));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateStatus(Long actingUserId, Long id, UpdateUserStatusRequest request) {
        if (actingUserId.equals(id)) {
            throw new BadRequestException("You cannot change your own status");
        }
        User user = find(id);
        user.setEnabled(request.enabled());
        return userMapper.toResponse(user);
    }

    @Override
    public List<RoleName> getRoles() {
        return Arrays.asList(RoleName.values());
    }

    private User find(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private Role findRole(RoleName name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role " + name + " not found"));
    }
}