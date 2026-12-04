package com.company.productorder.service.impl;

import com.company.productorder.dto.request.CartItemRequest;
import com.company.productorder.dto.request.CartItemUpdateRequest;
import com.company.productorder.dto.response.CartIssueResponse;
import com.company.productorder.dto.response.CartResponse;
import com.company.productorder.dto.response.CartValidationResponse;
import com.company.productorder.entity.Cart;
import com.company.productorder.entity.CartItem;
import com.company.productorder.entity.Product;
import com.company.productorder.exception.BadRequestException;
import com.company.productorder.exception.ResourceNotFoundException;
import com.company.productorder.mapper.CartMapper;
import com.company.productorder.repository.CartRepository;
import com.company.productorder.repository.ProductRepository;
import com.company.productorder.repository.UserRepository;
import com.company.productorder.service.CartService;
import com.company.productorder.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final InventoryService inventoryService;
    private final CartMapper cartMapper;

    @Override
    @Transactional
    public CartResponse getCart(Long userId) {
        return cartMapper.toResponse(getOrCreateCart(userId));
    }

    @Override
    @Transactional
    public CartResponse addItem(Long userId, CartItemRequest request) {
        Cart cart = getOrCreateCart(userId);
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResourceNotFoundException("Product", request.productId()));
        if (!product.isActive()) {
            throw new BadRequestException("Product '" + product.getName() + "' is not available");
        }
        CartItem existing = findItemByProduct(cart, product.getId());
        int newQuantity = request.quantity() + (existing == null ? 0 : existing.getQuantity());
        inventoryService.ensureAvailable(product.getId(), newQuantity);
        if (existing == null) {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(request.quantity());
            cart.getItems().add(item);
        } else {
            existing.setQuantity(newQuantity);
        }
        cartRepository.flush();
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse updateItem(Long userId, Long itemId, CartItemUpdateRequest request) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = findItem(cart, itemId);
        if (!item.getProduct().isActive()) {
            throw new BadRequestException("Product '" + item.getProduct().getName() + "' is not available");
        }
        inventoryService.ensureAvailable(item.getProduct().getId(), request.quantity());
        item.setQuantity(request.quantity());
        cartRepository.flush();
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse removeItem(Long userId, Long itemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = findItem(cart, itemId);
        cart.getItems().remove(item);
        cartRepository.flush();
        return cartMapper.toResponse(cart);
    }

    @Override
    @Transactional
    public void clear(Long userId) {
        Cart cart = getOrCreateCart(userId);
        cart.getItems().clear();
    }

    @Override
    @Transactional
    public CartValidationResponse validate(Long userId) {
        Cart cart = getOrCreateCart(userId);
        List<CartIssueResponse> issues = new ArrayList<>();
        if (cart.getItems().isEmpty()) {
            issues.add(new CartIssueResponse(null, null, "Cart is empty"));
        }
        for (CartItem item : cart.getItems()) {
            Product product = item.getProduct();
            if (!product.isActive()) {
                issues.add(new CartIssueResponse(product.getId(), product.getName(),
                        "Product is no longer available"));
                continue;
            }
            int available = product.getInventory() == null ? 0 : product.getInventory().getQuantity();
            if (item.getQuantity() > available) {
                issues.add(new CartIssueResponse(product.getId(), product.getName(),
                        "Insufficient stock. Requested: " + item.getQuantity() + ", available: " + available));
            }
        }
        return new CartValidationResponse(issues.isEmpty(), issues);
    }

    private Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(userRepository.getReferenceById(userId));
            return cartRepository.saveAndFlush(cart);
        });
    }

    private CartItem findItemByProduct(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    private CartItem findItem(Cart cart, Long itemId) {
        return cart.getItems().stream()
                .filter(item -> item.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", itemId));
    }
}