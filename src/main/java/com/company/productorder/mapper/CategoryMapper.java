package com.company.productorder.mapper;

import com.company.productorder.dto.response.CategoryResponse;
import com.company.productorder.entity.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryMapper {

    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription());
    }
}