package com.hr_assist.help.feature.interview.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;
    
    @Column(unique = true)
    private String path;

    // parent category for subCategory
    @ManyToOne
    @JoinColumn(name = "parent_id")
    private CategoryEntity parent;

    // child category
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CategoryEntity> children = new ArrayList<>();

    public CategoryEntity(String name, CategoryEntity parent) {
        this.name = name;
        this.parent = parent;
    }
    
    public CategoryEntity(String name, String path, CategoryEntity parent) {
        this.name = name;
        this.path = path;
        this.parent = parent;
    }
}
