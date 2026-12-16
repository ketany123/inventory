package com.inventory.service;

import com.inventory.dto.SupplierRequestDto;
import com.inventory.dto.SupplierResponseDto;
import com.inventory.entity.Supplier;
import com.inventory.exception.ResourceAlreadyExistsException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.SupplierRepository;
import lombok.Setter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;

    public SupplierService(SupplierRepository supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    // CREATE SUPPLIER
    @Transactional
    public SupplierResponseDto createSupplier(SupplierRequestDto dto) throws ResourceAlreadyExistsException {

        String email = dto.getEmail().trim().toLowerCase();

        if (supplierRepository.existsByEmail(email)) {
            throw new ResourceAlreadyExistsException(
                    "Supplier already exists with email: " + email);
        }

        Supplier supplier = new Supplier();
        supplier.setName(dto.getName().trim());
        supplier.setEmail(email);
        supplier.setPhone(dto.getPhone().trim());
        supplier.setAddress(dto.getAddress().trim());
        supplier.setActive(true);

        Supplier saved = supplierRepository.save(supplier);

        return mapToDto(saved);
    }

    // GET SUPPLIER BY ID
    @Transactional(readOnly = true)
    public SupplierResponseDto getSupplierById(Long id) throws ResourceNotFoundException {

        Supplier supplier = getSupplierOrThrow(id);

        return mapToDto(supplier);
    }

    // GET ALL ACTIVE SUPPLIERS
    @Transactional(readOnly = true)
    public List<SupplierResponseDto> getAllSuppliers() {

        return supplierRepository.findAll()
                .stream()
                .filter(Supplier::getActive)
                .map(this::mapToDto)
                .toList();
    }

    // UPDATE SUPPLIER
    @Transactional
    public SupplierResponseDto updateSupplier(
            Long id, SupplierRequestDto dto) throws ResourceAlreadyExistsException, ResourceNotFoundException {

        Supplier supplier = getSupplierOrThrow(id);

        String email = dto.getEmail().trim().toLowerCase();

        if (!supplier.getEmail().equals(email)
                && supplierRepository.existsByEmail(email)) {

            throw new ResourceAlreadyExistsException(
                    "Supplier already exists with email: " + email);
        }

        supplier.setName(dto.getName().trim());
        supplier.setEmail(email);
        supplier.setPhone(dto.getPhone().trim());
        supplier.setAddress(dto.getAddress().trim());

        return mapToDto(supplier);
    }

    // SOFT DELETE SUPPLIER
    @Transactional
    public void deleteSupplier(Long id) throws ResourceNotFoundException {

        Supplier supplier = getSupplierOrThrow(id);

        supplier.setActive(false);
    }

    // COMMON LOOKUP
    private Supplier getSupplierOrThrow(Long id) throws ResourceNotFoundException {

        return supplierRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Supplier not found with id: " + id));
    }

    // ENTITY TO DTO
    private SupplierResponseDto mapToDto(Supplier supplier) {

        SupplierResponseDto dto = new SupplierResponseDto();

        dto.setId(supplier.getId());
        dto.setName(supplier.getName());
        dto.setEmail(supplier.getEmail());
        dto.setPhone(supplier.getPhone());
        dto.setAddress(supplier.getAddress());
        dto.setActive(supplier.getActive());

        return dto;
    }
}
