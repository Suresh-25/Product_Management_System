package com.company.productorder.service.impl;

import com.company.productorder.dto.request.PriceUpdateRequest;
import com.company.productorder.dto.request.ProductRequest;
import com.company.productorder.dto.request.ProductStatusRequest;
import com.company.productorder.dto.response.PageResponse;
import com.company.productorder.dto.response.ProductResponse;
import com.company.productorder.entity.Category;
import com.company.productorder.entity.Inventory;
import com.company.productorder.entity.Product;
import com.company.productorder.exception.BadRequestException;
import com.company.productorder.exception.ResourceNotFoundException;
import com.company.productorder.mapper.ProductMapper;
import com.company.productorder.repository.CategoryRepository;
import com.company.productorder.repository.ProductRepository;
import com.company.productorder.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "name", "price");
    private static final int MAX_PAGE_SIZE = 100;

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Category category = findCategory(request.categoryId());
        Product product = new Product();
        applyDetails(product, request, category);
        product.setActive(true);
        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setQuantity(request.quantity());
        product.setInventory(inventory);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = findProduct(id);
        Category category = findCategory(request.categoryId());
        applyDetails(product, request, category);
        Inventory inventory = product.getInventory();
        if (inventory == null) {
            inventory = new Inventory();
            inventory.setProduct(product);
            product.setInventory(inventory);
        }
        inventory.setQuantity(request.quantity());
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updatePrice(Long id, PriceUpdateRequest request) {
        Product product = findProduct(id);
        product.setPrice(request.price());
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateStatus(Long id, ProductStatusRequest request) {
        Product product = findProduct(id);
        product.setActive(request.active());
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getActiveProducts(Long categoryId, int page, int size, String sortBy, String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Page<Product> result;
        if (categoryId != null) {
            ensureCategoryExists(categoryId);
            result = productRepository.findByCategoryIdAndActiveTrue(categoryId, pageable);
        } else {
            result = productRepository.findByActiveTrue(pageable);
        }
        return toPageResponse(result);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> getAllProducts(Long categoryId, int page, int size, String sortBy, String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Page<Product> result;
        if (categoryId != null) {
            ensureCategoryExists(categoryId);
            result = productRepository.findByCategoryId(categoryId, pageable);
        } else {
            result = productRepository.findAll(pageable);
        }
        return toPageResponse(result);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getActiveProduct(Long id) {
        Product product = findProduct(id);
        if (!product.isActive()) {
            throw new ResourceNotFoundException("Product", id);
        }
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return productMapper.toResponse(findProduct(id));
    }

    private void applyDetails(Product product, ProductRequest request, Category category) {
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setCategory(category);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    private void ensureCategoryExists(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category", id);
        }
    }

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new BadRequestException("Page index must not be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!SORTABLE_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Sorting by '" + sortBy + "' is not supported");
        }
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(sortDirection, sortBy));
    }

    private PageResponse<ProductResponse> toPageResponse(Page<Product> page) {
        List<ProductResponse> content = page.getContent().stream().map(productMapper::toResponse).toList();
        return new PageResponse<>(
                content,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isLast()
        );
    }
}