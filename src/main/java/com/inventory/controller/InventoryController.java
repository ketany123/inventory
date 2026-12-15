package com.inventory.controller;

import com.inventory.dto.InventoryRequestDto;
import com.inventory.dto.InventoryResponseDto;
import com.inventory.dto.StockOperationRequestDto;
import com.inventory.exception.ResourceAlreadyExistsException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    public ResponseEntity<InventoryResponseDto> createInventory(
            @Valid @RequestBody InventoryRequestDto dto) throws ResourceAlreadyExistsException, ResourceNotFoundException {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(inventoryService.createInventory(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InventoryResponseDto> getById(
            @PathVariable Long id) throws ResourceNotFoundException {

        return ResponseEntity.ok(
                inventoryService.getInventoryById(id));
    }

    @GetMapping
    public ResponseEntity<List<InventoryResponseDto>> getAll() {

        return ResponseEntity.ok(
                inventoryService.getAllInventory());
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<InventoryResponseDto>> getByProduct(
            @PathVariable Long productId) throws ResourceNotFoundException {

        return ResponseEntity.ok(
                inventoryService.getInventoryByProduct(productId));
    }

    @GetMapping("/warehouse/{warehouseId}")
    public ResponseEntity<List<InventoryResponseDto>> getByWarehouse(
            @PathVariable Long warehouseId) throws ResourceNotFoundException {

        return ResponseEntity.ok(
                inventoryService.getInventoryByWarehouse(warehouseId));
    }

    @PostMapping("/{id}/stock-in")
    public ResponseEntity<InventoryResponseDto> stockIn(
            @PathVariable Long id,
            @Valid @RequestBody StockOperationRequestDto dto) throws ResourceNotFoundException {

        return ResponseEntity.ok(inventoryService.stockIn(id, dto));
    }

    @PostMapping("/{id}/stock-out")
    public ResponseEntity<InventoryResponseDto> stockOut(
            @PathVariable Long id,
            @Valid @RequestBody StockOperationRequestDto dto) throws ResourceNotFoundException {

        return ResponseEntity.ok(inventoryService.stockOut(id, dto));
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<InventoryResponseDto> reserve(
            @PathVariable Long id,
            @Valid @RequestBody StockOperationRequestDto dto) throws ResourceNotFoundException {

        return ResponseEntity.ok(inventoryService.reserveStock(id, dto));
    }

    @PostMapping("/{id}/release")
    public ResponseEntity<InventoryResponseDto> release(
            @PathVariable Long id,
            @Valid @RequestBody StockOperationRequestDto dto) throws ResourceNotFoundException {

        return ResponseEntity.ok(inventoryService.releaseStock(id, dto));
    }
}

