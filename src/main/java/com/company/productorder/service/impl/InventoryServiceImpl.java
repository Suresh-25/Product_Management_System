package com.company.productorder.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

import com.company.productorder.dto.request.InventoryAdjustRequest;
import com.company.productorder.dto.request.InventoryUpdateRequest;
import com.company.productorder.dto.response.InventoryResponse;
import com.company.productorder.entity.Inventory;
import com.company.productorder.exception.BadRequestException;
import com.company.productorder.exception.InsufficientInventoryException;
import com.company.productorder.exception.ResourceNotFoundException;
import com.company.productorder.mapper.InventoryMapper;
import com.company.productorder.repository.InventoryRepository;
import com.company.productorder.service.InventoryService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryMapper inventoryMapper;
    
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getByProductId(Long productId) {
        return inventoryMapper.toResponse(find(productId));
    }

    @Override
    @Transactional
    public InventoryResponse setQuantity(Long productId, InventoryUpdateRequest request) {
        Inventory inventory = findForUpdate(productId);
        inventory.setQuantity(request.quantity());
        return inventoryMapper.toResponse(inventory);
    }

    @Override
    @Transactional
    public InventoryResponse adjust(Long productId, InventoryAdjustRequest request) {
        Inventory inventory = findForUpdate(productId);
        long updated = (long) inventory.getQuantity() + request.delta();
        if (updated < 0) {
            throw new BadRequestException("Stock cannot go below zero. Current stock: " + inventory.getQuantity());
        }
        if (updated > Integer.MAX_VALUE) {
            throw new BadRequestException("Stock exceeds the maximum allowed value");
        }
        inventory.setQuantity((int) updated);
        return inventoryMapper.toResponse(inventory);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStock(int threshold) {
        if (threshold < 0) {
            throw new BadRequestException("Threshold must not be negative");
        }
        return inventoryRepository.findByQuantityLessThanEqualOrderByQuantityAsc(threshold)
                .stream()
                .map(inventoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public void ensureAvailable(Long productId, int quantity) {
        Inventory inventory = find(productId);
        if (quantity > inventory.getQuantity()) {
            throw new InsufficientInventoryException(
                    productId, inventory.getProduct().getName(), quantity, inventory.getQuantity());
        }
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void reduceStock(Long productId, int quantity) {
        if (quantity < 1) {
            throw new BadRequestException("Quantity must be at least 1");
        }
        Inventory inventory = findForUpdate(productId);
        if (quantity > inventory.getQuantity()) {
            throw new InsufficientInventoryException(
                    productId, inventory.getProduct().getName(), quantity, inventory.getQuantity());
        }
        inventory.setQuantity(inventory.getQuantity() - quantity);
    }

    private Inventory find(Long productId) {
        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory for product", productId));
    }

    private Inventory findForUpdate(Long productId) {
        Inventory inventory = inventoryRepository.findByProductIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory for product", productId));
        entityManager.refresh(inventory, LockModeType.PESSIMISTIC_WRITE);
        return inventory;
    }
}