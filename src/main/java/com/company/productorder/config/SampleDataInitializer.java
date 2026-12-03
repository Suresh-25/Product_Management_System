package com.company.productorder.config;

import com.company.productorder.entity.Category;
import com.company.productorder.entity.Inventory;
import com.company.productorder.entity.Product;
import com.company.productorder.entity.Role;
import com.company.productorder.entity.User;
import com.company.productorder.enums.RoleName;
import com.company.productorder.repository.CategoryRepository;
import com.company.productorder.repository.ProductRepository;
import com.company.productorder.repository.RoleRepository;
import com.company.productorder.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Order(2)
@RequiredArgsConstructor
public class SampleDataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.sample-data:false}")
    private boolean enabled;

    @Override
    public void run(String... args) {
        if (!enabled) {
            return;
        }
        createUser("Sample Admin", "admin@example.com", "Admin@1234", RoleName.ADMIN);
        createUser("Sample User", "user@example.com", "User@1234", RoleName.USER);

        if (categoryRepository.count() > 0) {
            return;
        }
        Category electronics = createCategory("Electronics", "Phones, laptops and accessories");
        Category books = createCategory("Books", "Technical and fiction books");
        Category clothing = createCategory("Clothing", "Men and women apparel");

        createProduct("Smartphone", "6.5 inch display, 128 GB", "499.99", electronics, 50);
        createProduct("Laptop", "14 inch, 16 GB RAM", "899.00", electronics, 20);
        createProduct("Wireless Earbuds", "Noise cancelling", "59.90", electronics, 100);
        createProduct("Clean Code", "Robert C. Martin", "35.50", books, 40);
        createProduct("Effective Java", "Joshua Bloch", "42.00", books, 30);
        createProduct("Cotton T-Shirt", "Regular fit", "12.99", clothing, 200);
    }

    private Category createCategory(String name, String description) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    private void createProduct(String name, String description, String price, Category category, int quantity) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setActive(true);
        product.setCategory(category);
        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantity(quantity);
        product.setInventory(inventory);
        productRepository.save(product);
    }

    private void createUser(String name, String email, String password, RoleName roleName) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        Role role = roleRepository.findByName(roleName).orElseThrow();
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setEnabled(true);
        user.setRole(role);
        userRepository.save(user);
    }
}