package com.company.productorder.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.company.productorder.entity.Role;
import com.company.productorder.entity.User;
import com.company.productorder.enums.RoleName;
import com.company.productorder.repository.RoleRepository;
import com.company.productorder.repository.UserRepository;

import lombok.RequiredArgsConstructor;


@Component
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.super-admin-email}")
    private String superAdminEmail;

    @Value("${app.seed.super-admin-password}")
    private String superAdminPassword;

    @Override
    public void run(String... args) {
        for (RoleName roleName : RoleName.values()) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = new Role();
                role.setName(roleName);
                roleRepository.save(role);
            }
        }
        if (!userRepository.existsByEmail(superAdminEmail)) {
            Role role = roleRepository.findByName(RoleName.SUPER_ADMIN).orElseThrow();
            User user = new User();
            user.setName("Super Admin");
            user.setEmail(superAdminEmail);
            user.setPassword(passwordEncoder.encode(superAdminPassword));
            user.setEnabled(true);
            user.setRole(role);
            userRepository.save(user);
        }
    }
}