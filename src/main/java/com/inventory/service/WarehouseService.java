package com.inventory.service;

import com.inventory.dto.WarehouseRequestDto;
import com.inventory.dto.WarehouseResponseDto;
import com.inventory.entity.Warehouse;
import com.inventory.exception.ResourceAlreadyExistsException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.InventoryRepository;
import com.inventory.repository.WarehouseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final InventoryRepository inventoryRepository;

    public WarehouseService(WarehouseRepository warehouseRepository, InventoryRepository inventoryRepository){
        this.warehouseRepository=warehouseRepository;
        this.inventoryRepository = inventoryRepository;
    }

    @Transactional
    public WarehouseResponseDto createWarehouse(WarehouseRequestDto warehouseRequestDto)
            throws ResourceAlreadyExistsException {

        if(warehouseRepository.existsByCode(warehouseRequestDto.getCode())){
            throw  new ResourceAlreadyExistsException("Warehouse already exists by code ");
        }
        Warehouse warehouse= mapToEntity(warehouseRequestDto);
        Warehouse save = warehouseRepository.save(warehouse);
        return mapToDto(save);
    }

    @Transactional(readOnly = true)
    public WarehouseResponseDto getById(Long id) throws ResourceNotFoundException {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found by Id"));

        return mapToDto(warehouse);
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponseDto> getAllWarehouses(){
        List<Warehouse> all = warehouseRepository.findAll();
        return all.stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional
    public WarehouseResponseDto updateWarehouse(Long id, WarehouseRequestDto warehouseRequestDto)
            throws ResourceNotFoundException, ResourceAlreadyExistsException {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found by Id"));

        if(!warehouse.getCode().equals(warehouseRequestDto.getCode()) &&
                warehouseRepository.existsByCode(warehouseRequestDto.getCode())){
            throw new ResourceAlreadyExistsException("Warehouse already exixts by code");
        }

        warehouse.setName(warehouseRequestDto.getName());
        warehouse.setCode(warehouseRequestDto.getCode());
        warehouse.setLocation(warehouseRequestDto.getLocation());

        return mapToDto(warehouse);

    }

    @Transactional
    public void deleteWarehouse(Long id) throws ResourceNotFoundException, ResourceAlreadyExistsException {
        Warehouse warehouse = warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found by Id"));

        if (inventoryRepository.existsByWarehouseId(id)) {
            throw new ResourceAlreadyExistsException(
                    "Cannot delete warehouse because inventory records exist");
        }

        warehouseRepository.delete(warehouse);
    }

    private Warehouse mapToEntity(WarehouseRequestDto warehouseRequestDto){
        Warehouse warehouse= new Warehouse();

        warehouse.setCode(warehouseRequestDto.getCode());
        warehouse.setName(warehouseRequestDto.getName());
        warehouse.setLocation(warehouseRequestDto.getLocation());

        return warehouse;
    }

    private WarehouseResponseDto mapToDto(Warehouse warehouse){
        WarehouseResponseDto warehouseResponseDto= new WarehouseResponseDto();

        warehouseResponseDto.setId(warehouse.getId());
        warehouseResponseDto.setName(warehouse.getName());
        warehouseResponseDto.setCode(warehouse.getCode());
        warehouseResponseDto.setActive(warehouse.getActive());
        warehouseResponseDto.setLocation(warehouse.getLocation());

        return warehouseResponseDto;

    }

}
