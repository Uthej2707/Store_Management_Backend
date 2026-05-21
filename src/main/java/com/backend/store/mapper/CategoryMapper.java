package com.backend.store.mapper;

import com.backend.store.DTO.CategoryDTO;
import com.backend.store.entity.Category;

public class CategoryMapper {

    public static CategoryDTO todto(Category category) {
        if (category == null) return null;

        Long parentId = category.getParentCategory() != null
                ? category.getParentCategory().getId()
                : null;

        return new CategoryDTO(
                category.getId(),
                category.getName(),
                category.getDescription(),
                parentId
        );
    }
}