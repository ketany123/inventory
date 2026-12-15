package com.inventory.service;


import com.inventory.dto.InventoryRequestDto;
import com.inventory.dto.InventoryResponseDto;
import com.inventory.dto.StockOperationRequestDto;
import com.inventory.entity.Inventory;
import com.inventory.entity.Product;
import com.inventory.entity.Warehouse;
import com.inventory.exception.InsufficientStockException;
import com.inventory.exception.ResourceAlreadyExistsException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.InventoryRepository;
import com.inventory.repository.ProductRepository;
import com.inventory.repository.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository) {

        this.inventoryRepository = inventoryRepository;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
    }

    // CREATE INVENTORY
    @Transactional
    public InventoryResponseDto createInventory(
            InventoryRequestDto dto) throws ResourceAlreadyExistsException, ResourceNotFoundException {

        if (inventoryRepository.existsByProductIdAndWarehouseId(
                dto.getProductId(), dto.getWarehouseId())) {

            throw new ResourceAlreadyExistsException(
                    "Inventory already exists for this product and warehouse");
        }

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        Warehouse warehouse = warehouseRepository.findById(dto.getWarehouseId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Warehouse not found"));

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setWarehouse(warehouse);
        inventory.setQuantity(dto.getQuantity());
        inventory.setReservedQuantity(0);

        Inventory saved = inventoryRepository.save(inventory);

        return mapToDto(saved);
    }

    // GET BY ID
    @Transactional(readOnly = true)
    public InventoryResponseDto getInventoryById(Long id) throws ResourceNotFoundException {

        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Inventory not found"));

        return mapToDto(inventory);
    }

    // GET ALL
    @Transactional(readOnly = true)
    public List<InventoryResponseDto> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    // GET BY PRODUCT
    @Transactional(readOnly = true)
    public List<InventoryResponseDto> getInventoryByProduct(Long productId) throws ResourceNotFoundException {

        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found");
        }

        return inventoryRepository.findByProductId(productId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    // GET BY WAREHOUSE
    @Transactional(readOnly = true)
    public List<InventoryResponseDto> getInventoryByWarehouse(Long warehouseId) throws ResourceNotFoundException {

        if (!warehouseRepository.existsById(warehouseId)) {
            throw new ResourceNotFoundException("Warehouse not found");
        }

        return inventoryRepository.findByWarehouseId(warehouseId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    // STOCK IN
    @Transactional
    public InventoryResponseDto stockIn(
            Long id, StockOperationRequestDto dto) throws ResourceNotFoundException {

        Inventory inventory = getInventoryForUpdate(id);

        inventory.setQuantity(
                Math.addExact(inventory.getQuantity(), dto.getQuantity()));

        return mapToDto(inventory);
    }

    // STOCK OUT
    @Transactional
    public InventoryResponseDto stockOut(
            Long id, StockOperationRequestDto dto) throws ResourceNotFoundException {

        Inventory inventory = getInventoryForUpdate(id);

        int available = inventory.getQuantity()
                - inventory.getReservedQuantity();

        if (available < dto.getQuantity()) {
            throw new InsufficientStockException(
                    "Insufficient available stock");
        }

        inventory.setQuantity(
                inventory.getQuantity() - dto.getQuantity());

        return mapToDto(inventory);
    }

    // RESERVE STOCK
    @Transactional
    public InventoryResponseDto reserveStock(
            Long id, StockOperationRequestDto dto) throws ResourceNotFoundException {

        Inventory inventory = getInventoryForUpdate(id);

        int available = inventory.getQuantity()
                - inventory.getReservedQuantity();

        if (available < dto.getQuantity()) {
            throw new InsufficientStockException(
                    "Not enough stock available to reserve");
        }

        inventory.setReservedQuantity(
                Math.addExact(
                        inventory.getReservedQuantity(),
                        dto.getQuantity()));

        return mapToDto(inventory);
    }

    // RELEASE RESERVED STOCK
    @Transactional
    public InventoryResponseDto releaseStock(
            Long id, StockOperationRequestDto dto) throws ResourceNotFoundException {

        Inventory inventory = getInventoryForUpdate(id);

        if (inventory.getReservedQuantity() < dto.getQuantity()) {
            throw new InsufficientStockException(
                    "Release quantity exceeds reserved quantity");
        }

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() - dto.getQuantity());

        return mapToDto(inventory);
    }

    // COMMON LOCKED INVENTORY LOOKUP
    private Inventory getInventoryForUpdate(Long id) throws ResourceNotFoundException {

        return inventoryRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Inventory not found"));
    }

    // ENTITY TO DTO
    private InventoryResponseDto mapToDto(Inventory inventory) {

        InventoryResponseDto dto = new InventoryResponseDto();

        dto.setId(inventory.getId());

        dto.setProductId(inventory.getProduct().getId());
        dto.setProductName(inventory.getProduct().getName());

        dto.setWarehouseId(inventory.getWarehouse().getId());
        dto.setWarehouseName(inventory.getWarehouse().getName());

        dto.setQuantity(inventory.getQuantity());
        dto.setReservedQuantity(inventory.getReservedQuantity());

        dto.setAvailableQuantity(
                inventory.getQuantity() - inventory.getReservedQuantity());

        return dto;
    }
}

