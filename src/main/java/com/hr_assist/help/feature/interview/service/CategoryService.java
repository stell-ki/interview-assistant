package com.hr_assist.help.feature.interview.service;

import com.hr_assist.help.feature.interview.entity.CategoryEntity;
import com.hr_assist.help.feature.interview.entity.CategoryTranslationEntity;
import com.hr_assist.help.feature.interview.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    
    /**
     * Создаёт категорию с переводами на разные языки.
     * @param path уникальный путь (например, "/Java/Core")
     * @param parent родительская категория (может быть null)
     * @param names карта: languageCode -> название категории
     * @param descriptions карта: languageCode -> описание (может быть null)
     */
    @Transactional
    public CategoryEntity createCategory(String path, CategoryEntity parent,
                                         Map<String, String> names,
                                         Map<String, String> descriptions) {
        CategoryEntity category = new CategoryEntity(path, parent);
        category = categoryRepository.save(category);

        // Сохраняем переводы
        for (Map.Entry<String, String> entry : names.entrySet()) {
            String lang = entry.getKey();
            String name = entry.getValue();
            String description = (descriptions != null) ? descriptions.get(lang) : null;
            CategoryTranslationEntity translation = new CategoryTranslationEntity();
            translation.setCategory(category);
            translation.setLanguageCode(lang);
            translation.setName(name);
            translation.setDescription(description);
            category.getTranslations().add(translation);
        }
        // Каскадное сохранение (cascade = CascadeType.ALL)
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

 
}
