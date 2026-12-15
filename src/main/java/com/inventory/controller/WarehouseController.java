package com.inventory.controller;

import com.inventory.dto.WarehouseRequestDto;
import com.inventory.dto.WarehouseRequestDto;
import com.inventory.dto.WarehouseResponseDto;
import com.inventory.dto.WarehouseResponseDto;
import com.inventory.exception.ResourceAlreadyExistsException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.service.WarehouseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouse")
public class WarehouseController {
    
    private final WarehouseService warehouseService;
    
    public WarehouseController(WarehouseService warehouseService){
        this.warehouseService=warehouseService;
    }


    @PostMapping
    public ResponseEntity<WarehouseResponseDto> createWarehouse(
            @Valid @RequestBody WarehouseRequestDto warehouseRequestDto
    )
            throws ResourceAlreadyExistsException {

        WarehouseResponseDto warehouseResponseDto= warehouseService.createWarehouse(warehouseRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(warehouseResponseDto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseResponseDto> getWarehouseById(@PathVariable Long id) throws ResourceNotFoundException {
        WarehouseResponseDto warehouseResponseDto= warehouseService.getById(id);

        return ResponseEntity.ok(warehouseResponseDto);
    }

    @GetMapping
    public ResponseEntity<List<WarehouseResponseDto>> getAllWarehouses(){
        List<WarehouseResponseDto> allWarehouses= warehouseService.getAllWarehouses();
        return ResponseEntity.ok(allWarehouses);
    }

    @PutMapping("/{id}")
    public ResponseEntity<WarehouseResponseDto> updateProduct(@PathVariable Long id,
                                                            @Valid @RequestBody WarehouseRequestDto warehouseRequestDto)
            throws ResourceAlreadyExistsException, ResourceNotFoundException {

        WarehouseResponseDto warehouseResponseDto= warehouseService.updateWarehouse(id,warehouseRequestDto);
        return ResponseEntity.ok(warehouseResponseDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) throws ResourceNotFoundException, ResourceAlreadyExistsException {
        warehouseService.deleteWarehouse(id);
        return ResponseEntity.noContent().build();
    }
    
}
