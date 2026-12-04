package com.company.productorder.mapper;

import com.company.productorder.dto.response.ProductResponse;
import com.company.productorder.entity.Category;
import com.company.productorder.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductResponse toResponse(Product product) {
        Category category = product.getCategory();
        int quantity = product.getInventory() == null ? 0 : product.getInventory().getQuantity();
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.isActive(),
                category == null ? null : category.getId(),
                category == null ? null : category.getName(),
                quantity
        );
    }
}