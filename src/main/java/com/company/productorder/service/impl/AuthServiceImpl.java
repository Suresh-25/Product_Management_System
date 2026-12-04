package com.company.productorder.service.impl;

import com.company.productorder.dto.request.LoginRequest;
import com.company.productorder.dto.request.RegisterRequest;
import com.company.productorder.dto.response.AuthResponse;
import com.company.productorder.dto.response.UserResponse;
import com.company.productorder.entity.Role;
import com.company.productorder.entity.User;
import com.company.productorder.enums.RoleName;
import com.company.productorder.exception.DuplicateResourceException;
import com.company.productorder.exception.ResourceNotFoundException;
import com.company.productorder.repository.RoleRepository;
import com.company.productorder.repository.UserRepository;
import com.company.productorder.security.JwtService;
import com.company.productorder.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email already registered");
        }
        Role role = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new ResourceNotFoundException("Role USER not found"));
        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        user.setRole(role);
        User saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getName(), saved.getEmail(), role.getName(), saved.isEnabled());
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        if (!user.isEnabled()) {
            throw new DisabledException("Account is disabled");
        }
        String token = jwtService.generateToken(user.getEmail(), user.getRole().getName().name());
        return new AuthResponse(token, "Bearer", user.getEmail(), user.getRole().getName());
    }
}