package com.inventory.service;

import com.inventory.dto.ProductRequestDto;
import com.inventory.dto.ProductResponseDto;
import com.inventory.entity.Category;
import com.inventory.entity.Product;
import com.inventory.exception.ResourceAlreadyExistsException;
import com.inventory.exception.ResourceNotFoundException;
import com.inventory.repository.CategoryRepository;
import com.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository){
        this.productRepository=productRepository;
        this.categoryRepository=categoryRepository;
    }

    @Transactional
    public ProductResponseDto createProduct(ProductRequestDto productRequestDto)
            throws ResourceAlreadyExistsException, ResourceNotFoundException {
        if(productRepository.existsBySku(productRequestDto.getSku())){
            throw new ResourceAlreadyExistsException("Product Already Exists by SKU" + productRequestDto.getSku());
        }
        if(!categoryRepository.existsById(productRequestDto.getCategoryId())){
            throw new ResourceNotFoundException("Category Not found with id" + productRequestDto.getCategoryId());
        }
        Product product= mapToProduct(productRequestDto);
        product= productRepository.save(product);
        return mapToDto(product);
    }

    @Transactional(readOnly = true)
    public ProductResponseDto getProductById(Long id) throws ResourceNotFoundException {
        Product product= productRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Product Not FOund by id- " + id));
        return mapToDto(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponseDto> getAllProducts() {
        List<Product> all = productRepository.findAll();
        return all.stream()
                .map(this::mapToDto)
                .toList();
    }

    @Transactional
    public ProductResponseDto updateProduct(Long productId,ProductRequestDto productRequestDto)
            throws ResourceNotFoundException , ResourceAlreadyExistsException{


        Product product= productRepository.findById(productId)
                .orElseThrow(()-> new ResourceNotFoundException("Product Not Found by sku- " ));

        if(!product.getSku().equals(productRequestDto.getSku())
                && productRepository.existsBySku(productRequestDto.getSku())){
            throw new ResourceAlreadyExistsException("Already existx by SKu");
        }

        product.setName(productRequestDto.getName());
        product.setPrice(productRequestDto.getPrice());
        product.setSku(productRequestDto.getSku());
        product.setDescription(productRequestDto.getDescription());
        product.setCategory(getCategoryById(productRequestDto.getCategoryId()));
        return mapToDto(product);

    }

    public void deleteProductById(Long id) throws ResourceNotFoundException {
        Product product= productRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Product Not FOund by id- " + id));
    productRepository.delete(product);
    }


    @Transactional(readOnly = true)
    public List<ProductResponseDto> getProductByCategory(Long categoryId){
        List<Product> all = productRepository.findByCategoryId(categoryId);

      return all.stream()
                .map(this::mapToDto)
                .toList();
    }

    private Category getCategoryById(Long categoryId) throws ResourceNotFoundException {

        return categoryRepository.findById(categoryId)
                .orElseThrow(()-> new ResourceNotFoundException("Category not found"));
    }


    private Product mapToProduct(ProductRequestDto productRequestDto) throws ResourceNotFoundException {
        Product product= new Product();
        product.setName(productRequestDto.getName());
        product.setPrice(productRequestDto.getPrice());
        product.setSku(productRequestDto.getSku());
        product.setDescription(productRequestDto.getDescription());
        product.setCategory(getCategoryById(productRequestDto.getCategoryId()));
        return product;
    }

    private ProductResponseDto mapToDto(Product product){
        ProductResponseDto productResponseDto= new ProductResponseDto();
        productResponseDto.setId(product.getId());
        productResponseDto.setName(product.getName());
        productResponseDto.setSku(product.getSku());
        productResponseDto.setPrice(product.getPrice());
        productResponseDto.setDescription(product.getDescription());
        productResponseDto.setActive(product.getActive());
        productResponseDto.setCategoryId(product.getCategory().getId());
        productResponseDto.setCategoryName(product.getCategory().getName());
        return productResponseDto;

    }
}
