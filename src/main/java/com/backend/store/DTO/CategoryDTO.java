package com.backend.store.DTO;

import lombok.Data;

@Data
public class CategoryDTO {

    private Long id;
    private String name;
    private String description;
    private Long parentId;

    public CategoryDTO() {}

    public CategoryDTO(Long id, String name, String description, Long parentId) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.parentId = parentId;
    }
}