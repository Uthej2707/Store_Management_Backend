package com.backend.store.controller;

import com.backend.store.DTO.CategoryDTO;
import com.backend.store.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService){
        this.categoryService = categoryService;
    }

    // ✅ Create Category from React JSON body
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDTO createCategory(@RequestBody CategoryDTO categoryDTO){

        if (categoryDTO == null) {
            throw new IllegalArgumentException("Request body cannot be null");
        }

        return categoryService.createCategory(categoryDTO);
    }

    // ✅ Create Category with Parent using request params
    @PostMapping("/with-parent")
    public CategoryDTO createCategoryWithParent(
            @RequestParam String name,
            @RequestParam(required = false) Long parentId) {

        return categoryService.createCategory(name, parentId);
    }

    // ✅ Get All Categories
    @GetMapping
    public List<CategoryDTO> getAllCategories(){
        return categoryService.getAllCategories();
    }

    // ✅ Update Category
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDTO> updateCategory(
            @PathVariable Long id,
            @RequestBody CategoryDTO categoryDTO) {

        CategoryDTO updatedCategory = categoryService.updateCategory(id, categoryDTO);

        return ResponseEntity.ok(updatedCategory);
    }

    // ✅ Delete Category
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCategory(@PathVariable Long id) {

        categoryService.deleteCategory(id);

        return ResponseEntity.ok("Category deleted successfully");
    }
}