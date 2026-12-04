package com.company.productorder.service;

import com.company.productorder.dto.request.PriceUpdateRequest;
import com.company.productorder.dto.request.ProductRequest;
import com.company.productorder.dto.request.ProductStatusRequest;
import com.company.productorder.dto.response.PageResponse;
import com.company.productorder.dto.response.ProductResponse;

public interface ProductService {

    ProductResponse create(ProductRequest request);

    ProductResponse update(Long id, ProductRequest request);

    ProductResponse updatePrice(Long id, PriceUpdateRequest request);

    ProductResponse updateStatus(Long id, ProductStatusRequest request);

    PageResponse<ProductResponse> getActiveProducts(Long categoryId, int page, int size, String sortBy, String direction);

    PageResponse<ProductResponse> getAllProducts(Long categoryId, int page, int size, String sortBy, String direction);

    ProductResponse getActiveProduct(Long id);

    ProductResponse getProduct(Long id);
}