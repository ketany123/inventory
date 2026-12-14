package com.inventory.service;

import com.inventory.dto.CategoryRequestDto;
import com.inventory.dto.CategoryResponseDto;
import com.inventory.entity.Category;
import com.inventory.exception.ResourceAlreadyExistsException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements  CategoryService{

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository){
        this.categoryRepository=categoryRepository;
    }

    @Override
    public CategoryResponseDto createCategory(CategoryRequestDto categoryRequestDto) throws ResourceAlreadyExistsException {
        Category category= mapToCategory(categoryRequestDto);
        if(categoryRepository.existsByName(category.getName())){
            throw new ResourceAlreadyExistsException("Resource Aleady Exist");
        }
        Category save = categoryRepository.save(category);
        return mapToDto(save);
    }

    @Override
    public CategoryResponseDto getCategoryById(Long id) throws ResourceNotFoundException {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Not Found"));
    return mapToDto(category);
    }

    @Override
    public List<CategoryResponseDto> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();

        return categories.stream().map(this::mapToDto).toList();
    }

    @Override
    public void deleteCategory(Long id) throws ResourceNotFoundException {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Not Found"));

        categoryRepository.delete(category);
    }

    private CategoryResponseDto mapToDto(Category category){
        CategoryResponseDto categoryResponseDto= new CategoryResponseDto();

        categoryResponseDto.setId(category.getId());
        categoryResponseDto.setName(category.getName());
        categoryResponseDto.setDescription(category.getDescription());

        return categoryResponseDto;
    }

    private Category mapToCategory(CategoryRequestDto categoryRequestDto){
        Category category= new Category();
        category.setName(categoryRequestDto.getName());
        category.setDescription(categoryRequestDto.getDescription());

        return category;
    }

}
