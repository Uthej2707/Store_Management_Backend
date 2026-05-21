package com.backend.store.service;

import com.backend.store.entity.Product;
import com.backend.store.entity.Category;
import com.backend.store.exception.ResourceNotFoundException;
import com.backend.store.repository.ProductRepository;
import com.backend.store.repository.CategoryRepository;
import com.backend.store.DTO.ProductDTO;
import com.backend.store.DTO.ProductResponseDTO;
import com.backend.store.mapper.ProductMapper;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.*;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository,
                          CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    // ✅ 1. Get Products by Category
    public List<ProductResponseDTO> getProductsByCategory(String categoryName) {

        if (categoryName == null || categoryName.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        List<Product> products =
                productRepository.findByCategory_Name(categoryName);

        return products.stream()
                .map(ProductMapper::toDTO)
                .toList();
    }

    // ✅ 2. Create Product
    public ProductResponseDTO createProduct(ProductDTO dto) {

        validateProductDTO(dto);

        Category category = categoryRepository
                .findByName(dto.getCategoryName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));

        Product product = new Product();
        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        product.setCategory(category);

        Product savedProduct = productRepository.save(product);

        return ProductMapper.toDTO(savedProduct);
    }

    // ✅ 3. Update Product
    public ProductResponseDTO updateProduct(Long id, ProductDTO dto) {

        validateProductDTO(dto);

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Product not found"));

        product.setName(dto.getName());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());

        // 🔥 Consistent approach → use categoryName (NOT id)
        if (dto.getCategoryName() != null) {
            Category category = categoryRepository
                    .findByName(dto.getCategoryName())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Category not found"));

            product.setCategory(category);
        }

        Product updated = productRepository.save(product);

        return ProductMapper.toDTO(updated);
    }

    // ✅ 4. Delete Product
    public void deleteProduct(Long id) {

        if (!productRepository.existsById(id)) {
            throw new ResourceNotFoundException("Product not found");
        }

        productRepository.deleteById(id);
    }

    // ✅ 5. Get All Products (Pagination)
    public Page<ProductResponseDTO> getProducts(int page, int size, String sortBy) {

        Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy));

        Page<Product> productPage = productRepository.findAll(pageable);

        return productPage.map(ProductMapper::toDTO);
    }

    // 🔥 Common Validation Method
    private void validateProductDTO(ProductDTO dto) {

        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty");
        }

        if (dto.getPrice() == null || dto.getPrice() <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }

        if (dto.getStock() == null || dto.getStock() < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }

        if (dto.getCategoryName() == null || dto.getCategoryName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required");
        }
    }
}