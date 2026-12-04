package com.company.productorder.service.impl;

import com.company.productorder.dto.request.CategoryRequest;
import com.company.productorder.dto.response.CategoryResponse;
import com.company.productorder.entity.Category;
import com.company.productorder.exception.BadRequestException;
import com.company.productorder.exception.DuplicateResourceException;
import com.company.productorder.exception.ResourceNotFoundException;
import com.company.productorder.mapper.CategoryMapper;
import com.company.productorder.repository.CategoryRepository;
import com.company.productorder.repository.ProductRepository;
import com.company.productorder.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().trim();
        if (categoryRepository.existsByName(name)) {
            throw new DuplicateResourceException("Category already exists with name '" + name + "'");
        }
        Category category = new Category();
        category.setName(name);
        category.setDescription(request.description());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findCategory(id);
        String name = request.name().trim();
        if (categoryRepository.existsByNameAndIdNot(name, id)) {
            throw new DuplicateResourceException("Category already exists with name '" + name + "'");
        }
        category.setName(name);
        category.setDescription(request.description());
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = findCategory(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new BadRequestException("Category has products and cannot be deleted");
        }
        categoryRepository.delete(category);
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return categoryMapper.toResponse(findCategory(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream().map(categoryMapper::toResponse).toList();
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}