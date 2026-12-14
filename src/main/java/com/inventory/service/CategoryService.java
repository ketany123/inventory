package com.inventory.service;

import com.inventory.dto.CategoryRequestDto;
import com.inventory.dto.CategoryResponseDto;
import com.inventory.entity.Category;
import com.inventory.exception.ResourceAlreadyExistsException;
import com.inventory.exception.ResourceNotFoundException;

import java.util.List;

public interface CategoryService {
    CategoryResponseDto createCategory(CategoryRequestDto category) throws ResourceAlreadyExistsException;
    CategoryResponseDto getCategoryById(Long id) throws ResourceNotFoundException;
    List<CategoryResponseDto> getAllCategories();
    void deleteCategory(Long id) throws ResourceNotFoundException;
}
