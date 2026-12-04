package com.company.productorder.controller;

import com.company.productorder.dto.request.InventoryAdjustRequest;
import com.company.productorder.dto.request.InventoryUpdateRequest;
import com.company.productorder.dto.response.InventoryResponse;
import com.company.productorder.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/inventory")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminInventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryResponse>> getLowStock(
            @RequestParam(name = "threshold", defaultValue = "10") int threshold) {
        return ResponseEntity.ok(inventoryService.getLowStock(threshold));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getByProductId(@PathVariable("productId") Long productId) {
        return ResponseEntity.ok(inventoryService.getByProductId(productId));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<InventoryResponse> setQuantity(@PathVariable("productId") Long productId,
                                                         @Valid @RequestBody InventoryUpdateRequest request) {
        return ResponseEntity.ok(inventoryService.setQuantity(productId, request));
    }

    @PatchMapping("/{productId}/adjust")
    public ResponseEntity<InventoryResponse> adjust(@PathVariable("productId") Long productId,
                                                    @Valid @RequestBody InventoryAdjustRequest request) {
        return ResponseEntity.ok(inventoryService.adjust(productId, request));
    }
}