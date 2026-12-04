package com.company.productorder.service;

import com.company.productorder.dto.request.CheckoutRequest;
import com.company.productorder.dto.response.OrderResponse;
import com.company.productorder.dto.response.PageResponse;

import java.util.List;

public interface OrderService {

    OrderResponse checkout(Long userId, CheckoutRequest request);

    List<OrderResponse> getMyOrders(Long userId);

    OrderResponse getMyOrder(Long userId, Long orderId);

    PageResponse<OrderResponse> getAllOrders(int page, int size);

    OrderResponse getOrder(Long orderId);
}