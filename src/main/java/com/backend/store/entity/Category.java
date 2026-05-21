package com.backend.store.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.List;
import com.fasterxml.jackson.annotation.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    // Parent
    @ManyToOne
    @JoinColumn(name = "parent_id")
    @JsonBackReference(value = "category-hierarchy")
    private Category parentCategory;

    // Children
    @OneToMany(mappedBy = "parentCategory", cascade = CascadeType.ALL)
    @JsonManagedReference(value = "category-hierarchy")
    private List<Category> subCategories;

    // Products
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
    @JsonManagedReference(value = "category-product")
    private List<Product> products;
}