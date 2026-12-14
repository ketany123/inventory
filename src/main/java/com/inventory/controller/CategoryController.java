package com.inventory.controller;

import com.inventory.dto.CategoryRequestDto;
import com.inventory.dto.CategoryResponseDto;
import com.inventory.entity.Category;
import com.inventory.exception.ResourceAlreadyExistsException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService){
        this.categoryService=categoryService;
    }

    @PostMapping()
    public ResponseEntity<CategoryResponseDto> createCategory(@RequestBody @Valid CategoryRequestDto category) throws ResourceAlreadyExistsException {
        CategoryResponseDto category1 = categoryService.createCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(category1);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseDto> getCategoryById(@PathVariable Long id) throws ResourceNotFoundException {

            CategoryResponseDto categoryById = categoryService.getCategoryById(id);

        return ResponseEntity.ok(categoryById);
    }

    @GetMapping()
    public ResponseEntity<List<CategoryResponseDto>> getAllCategory(){
        List<CategoryResponseDto> allCategories = categoryService.getAllCategories();
        return ResponseEntity.ok(allCategories);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) throws ResourceNotFoundException {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

}
