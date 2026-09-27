package com.hr_assist.help.feature.interview.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"parent", "children", "translations"})
public class CategoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String path;

    // parent category for subCategory
    @ManyToOne
    @JoinColumn(name = "parent_id")
    private CategoryEntity parent;

    // child category
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<CategoryEntity> children = new ArrayList<>();
    
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<CategoryTranslationEntity> translations = new HashSet<>();

    public CategoryEntity(String path, CategoryEntity parent) {
    	this.path = path;
        this.parent = parent;
    }
    
    public CategoryEntity(String name, String path, CategoryEntity parent) {
        this.path = path;
        this.parent = parent;
    }

    // equals/hashCode только по id, hashCode — константа, чтобы не ломать Set при save()
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CategoryEntity other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
