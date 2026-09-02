package com.hr_assist.help.feature.interview.repository;

import com.hr_assist.help.feature.interview.entity.CategoryEntity;
import com.hr_assist.help.feature.interview.entity.QuestionEntity;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;

public interface QuestionRepository extends JpaRepository<QuestionEntity, Long> {

    List<QuestionEntity> findByCategory(CategoryEntity category);
    
    
    // Поиск случайных вопросов по категории (без подкатегорий)
    @Query(value = "SELECT * FROM questions WHERE category_id = :categoryId ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<QuestionEntity> findRandomByCategoryId(@Param("categoryId") Long categoryId, @Param("limit") int limit);

    // Поиск по пути категории (включая все подкатегории)
    @Query("SELECT q FROM QuestionEntity q WHERE q.category.path LIKE CONCAT(:path, '%')")
    List<QuestionEntity> findByCategoryPathStartingWith(@Param("path") String path);

    // Поиск случайных вопросов по пути категории
    @Query(value = "SELECT q.* FROM questions q JOIN categories c ON q.category_id = c.id WHERE c.path LIKE CONCAT(:path, '%') ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<QuestionEntity> findRandomByCategoryPath(@Param("path") String path, @Param("limit") int limit);
    

    // Получить все вопросы по пути категории с переводами (для загрузки данных)
    @Query("SELECT q FROM QuestionEntity q JOIN FETCH q.translations WHERE q.category.path LIKE CONCAT(:path, '%')")
    List<QuestionEntity> findByCategoryPathWithTranslations(@Param("path") String path);
    
    // Получить случайные вопросы по пути категории (включая подкатегории) с переводами постранично
    @Query("SELECT q FROM QuestionEntity q JOIN FETCH q.translations WHERE q.category.path LIKE CONCAT(:path, '%') ORDER BY RANDOM()")
    List<QuestionEntity> findRandomByCategoryPathWithTranslations(@Param("path") String path, Pageable pageable);
    
    
}
