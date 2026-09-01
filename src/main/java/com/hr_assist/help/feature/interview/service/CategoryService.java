package com.hr_assist.help.feature.interview.service;

import com.hr_assist.help.feature.interview.entity.CategoryEntity;
import com.hr_assist.help.feature.interview.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional
    public CategoryEntity createCategory(String name, CategoryEntity parent) {
        CategoryEntity category = new CategoryEntity(name, parent);
        String path = parent == null ? "/" + name : parent.getPath() + "/" + name;
        category.setPath(path);
        return categoryRepository.save(category);
    }

    @Transactional
    public CategoryEntity createCategoryWithPath(String name, String path, CategoryEntity parent) {
        CategoryEntity category = new CategoryEntity(name, path, parent);
        return categoryRepository.save(category);
    }

    public CategoryEntity getCategoryByPath(String path) {
        return categoryRepository.findByPath(path)
                .orElseThrow(() -> new RuntimeException("Category not found: " + path));
    }

    public CategoryEntity getCategoryByName(String name) {
        return categoryRepository.findByName(name)
                .orElseThrow(() -> new RuntimeException("Category not found: " + name));
    }
}
