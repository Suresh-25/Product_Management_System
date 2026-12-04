package com.company.productorder.service;

import com.company.productorder.dto.request.CartItemRequest;
import com.company.productorder.dto.request.CartItemUpdateRequest;
import com.company.productorder.dto.response.CartResponse;
import com.company.productorder.dto.response.CartValidationResponse;

public interface CartService {

    CartResponse getCart(Long userId);

    CartResponse addItem(Long userId, CartItemRequest request);

    CartResponse updateItem(Long userId, Long itemId, CartItemUpdateRequest request);

    CartResponse removeItem(Long userId, Long itemId);

    void clear(Long userId);

    CartValidationResponse validate(Long userId);
}