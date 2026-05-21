package com.backend.store.controller;

import com.backend.store.DTO.ProductDTO;
import com.backend.store.DTO.ProductResponseDTO;
import com.backend.store.DTO.ApiResponse;
import com.backend.store.service.ProductService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private static final Logger logger =
            LoggerFactory.getLogger(ProductController.class);

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // ✅ 1. Create Product
    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponseDTO>> createProduct(
            @Valid @RequestBody ProductDTO dto) {

        logger.info("Creating product: {}", dto.getName());

        ProductResponseDTO product = productService.createProduct(dto);

        return ResponseEntity.status(201).body(
                ApiResponse.<ProductResponseDTO>builder()
                        .status("success")
                        .data(product)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    // ✅ 2. Get Products by Category
    @GetMapping("/category/{name}")
    public ResponseEntity<ApiResponse<List<ProductResponseDTO>>> getProductsByCategory(
            @PathVariable String name) {

        logger.info("Fetching products for category: {}", name);

        List<ProductResponseDTO> products =
                productService.getProductsByCategory(name);

        return ResponseEntity.ok(
                ApiResponse.<List<ProductResponseDTO>>builder()
                        .status("success")
                        .data(products)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    // ✅ 3. Update Product
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponseDTO>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO dto) {

        logger.info("Updating product id: {}", id);

        ProductResponseDTO updated =
                productService.updateProduct(id, dto);

        return ResponseEntity.ok(
                ApiResponse.<ProductResponseDTO>builder()
                        .status("success")
                        .data(updated)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    // ✅ 4. Delete Product
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Object>> deleteProduct(
            @PathVariable Long id) {

        logger.info("Deleting product id: {}", id);

        productService.deleteProduct(id);

        return ResponseEntity.ok(
                ApiResponse.builder()
                        .status("success")
                        .data(Map.of("message", "Product deleted successfully"))
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }

    // ✅ 5. Get All Products (Pagination)
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ProductResponseDTO>>> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "name") String sortBy) {

        logger.info("Fetching products: page={}, size={}, sortBy={}", page, size, sortBy);

        Page<ProductResponseDTO> productPage =
                productService.getProducts(page, size, sortBy);

        return ResponseEntity.ok(
                ApiResponse.<Page<ProductResponseDTO>>builder()
                        .status("success")
                        .data(productPage)
                        .timestamp(LocalDateTime.now())
                        .build()
        );
    }
}