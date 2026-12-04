package com.company.productorder.service.impl;

import com.company.productorder.dto.request.CheckoutRequest;
import com.company.productorder.dto.response.CartIssueResponse;
import com.company.productorder.dto.response.CartValidationResponse;
import com.company.productorder.dto.response.OrderResponse;
import com.company.productorder.dto.response.PageResponse;
import com.company.productorder.entity.Address;
import com.company.productorder.entity.Cart;
import com.company.productorder.entity.CartItem;
import com.company.productorder.entity.Order;
import com.company.productorder.entity.OrderItem;
import com.company.productorder.enums.OrderStatus;
import com.company.productorder.exception.BadRequestException;
import com.company.productorder.exception.InvalidCartException;
import com.company.productorder.exception.ResourceNotFoundException;
import com.company.productorder.mapper.OrderMapper;
import com.company.productorder.repository.AddressRepository;
import com.company.productorder.repository.CartRepository;
import com.company.productorder.repository.OrderRepository;
import com.company.productorder.service.CartService;
import com.company.productorder.service.InventoryService;
import com.company.productorder.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final int MAX_PAGE_SIZE = 100;

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final CartService cartService;
    private final InventoryService inventoryService;
    private final OrderMapper orderMapper;

    @Override
    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest request) {
        Address address = addressRepository.findByIdAndUserId(request.addressId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", request.addressId()));

        CartValidationResponse validation = cartService.validate(userId);
        if (!validation.valid()) {
            String reasons = validation.issues().stream()
                    .map(CartIssueResponse::message)
                    .collect(Collectors.joining("; "));
            throw new InvalidCartException("Cart validation failed: " + reasons);
        }

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new InvalidCartException("Cart is empty"));

        Order order = new Order();
        order.setUser(cart.getUser());
        order.setAddress(address);
        order.setStatus(OrderStatus.PLACED);
        order.setCreatedAt(LocalDateTime.now());

        List<CartItem> cartItems = new ArrayList<>(cart.getItems());
        cartItems.sort(Comparator.comparing(item -> item.getProduct().getId()));

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cartItems) {
            inventoryService.reduceStock(cartItem.getProduct().getId(), cartItem.getQuantity());

            BigDecimal price = cartItem.getProduct().getPrice();
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(price);
            order.getItems().add(orderItem);

            total = total.add(price.multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.saveAndFlush(order);
        cart.getItems().clear();
        return orderMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return orderMapper.toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getAllOrders(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("Page index must not be negative");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new BadRequestException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        }
        Page<Order> result = orderRepository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        List<OrderResponse> content = result.getContent().stream().map(orderMapper::toResponse).toList();
        return new PageResponse<>(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        return orderMapper.toResponse(order);
    }
}