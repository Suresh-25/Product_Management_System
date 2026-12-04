package com.company.productorder.controller;

import com.company.productorder.dto.request.CreateUserRequest;
import com.company.productorder.dto.request.UpdateRoleRequest;
import com.company.productorder.dto.request.UpdateUserStatusRequest;
import com.company.productorder.dto.response.PageResponse;
import com.company.productorder.dto.response.UserResponse;
import com.company.productorder.enums.RoleName;
import com.company.productorder.security.CustomUserDetails;
import com.company.productorder.service.UserManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/super-admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class SuperAdminUserController {

    private final UserManagementService userManagementService;

    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>> getAll(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        return ResponseEntity.ok(userManagementService.getAll(page, size));
    }

    @GetMapping("/roles")
    public ResponseEntity<List<RoleName>> getRoles() {
        return ResponseEntity.ok(userManagementService.getRoles());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(userManagementService.getById(id));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userManagementService.create(request));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<UserResponse> updateRole(@AuthenticationPrincipal CustomUserDetails principal,
                                                   @PathVariable("id") Long id,
                                                   @Valid @RequestBody UpdateRoleRequest request) {
        return ResponseEntity.ok(userManagementService.updateRole(principal.getId(), id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponse> updateStatus(@AuthenticationPrincipal CustomUserDetails principal,
                                                     @PathVariable("id") Long id,
                                                     @Valid @RequestBody UpdateUserStatusRequest request) {
        return ResponseEntity.ok(userManagementService.updateStatus(principal.getId(), id, request));
    }
}