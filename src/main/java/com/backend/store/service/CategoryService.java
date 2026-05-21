package com.backend.store.service;

import com.backend.store.repository.CategoryRepository;
import com.backend.store.entity.Category;
import org.springframework.stereotype.Service;
import com.backend.store.mapper.CategoryMapper;
import com.backend.store.DTO.CategoryDTO;
import com.backend.store.exception.ResourceNotFoundException;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository){
        this.categoryRepository = categoryRepository;
    }

    public CategoryDTO createCategory(Category category) {

        if (category == null) {
            throw new IllegalArgumentException("Category should not be empty");
        }
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name should not be empty");
        }

        Category saved = categoryRepository.save(category);

        return CategoryMapper.todto(saved);   // ✅ FIXED
    }

    public CategoryDTO createCategory(String name, Long parentId) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Category name should not be empty");
        }

        Category category = new Category();
        category.setName(name);

        if (parentId != null) {
            Category parent = categoryRepository.findById(parentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found with id: " + parentId));

            category.setParentCategory(parent);
        }

        Category saved = categoryRepository.save(category);

        return CategoryMapper.todto(saved);   // ✅ FIXED (THIS WAS YOUR ERROR LINE)
    }

    public List<CategoryDTO> getAllCategories(){
        return categoryRepository.findAll()
                .stream()
                .map(CategoryMapper::todto)   // ✅ FIXED
                .toList();
    }

    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {

        // 1. Fetch existing category
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // 2. Update fields
        existingCategory.setName(categoryDTO.getName());
        existingCategory.setDescription(categoryDTO.getDescription());

        // 3. Save updated entity
        Category updatedCategory = categoryRepository.save(existingCategory);

        // 4. Convert to DTO
        return CategoryMapper.todto(updatedCategory);
    }

    public void deleteCategory(Long id) {

        // 1. Check if exists
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // 2. Delete
        categoryRepository.delete(category);
    }

    public CategoryDTO createCategory(CategoryDTO categoryDTO) {

        if (categoryDTO == null) {
            throw new IllegalArgumentException("Category should not be empty");
        }

        if (categoryDTO.getName() == null || categoryDTO.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name should not be empty");
        }

        Category category = new Category();
        category.setName(categoryDTO.getName());
        category.setDescription(categoryDTO.getDescription());

        Category saved = categoryRepository.save(category);

        return CategoryMapper.todto(saved);
    }
}