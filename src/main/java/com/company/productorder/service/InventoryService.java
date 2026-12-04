package com.company.productorder.service;

import com.company.productorder.dto.request.InventoryAdjustRequest;
import com.company.productorder.dto.request.InventoryUpdateRequest;
import com.company.productorder.dto.response.InventoryResponse;

import java.util.List;

public interface InventoryService {

    InventoryResponse getByProductId(Long productId);

    InventoryResponse setQuantity(Long productId, InventoryUpdateRequest request);

    InventoryResponse adjust(Long productId, InventoryAdjustRequest request);

    List<InventoryResponse> getLowStock(int threshold);

    void ensureAvailable(Long productId, int quantity);

    void reduceStock(Long productId, int quantity);
}