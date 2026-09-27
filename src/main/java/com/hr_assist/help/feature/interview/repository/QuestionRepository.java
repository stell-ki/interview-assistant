package com.hr_assist.help.feature.interview.repository;

import com.hr_assist.help.feature.interview.entity.CategoryEntity;
import com.hr_assist.help.feature.interview.entity.QuestionEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;

public interface QuestionRepository extends JpaRepository<QuestionEntity, Long> {

    List<QuestionEntity> findByCategory(CategoryEntity category);

    // 1) Случайные ID по пути категории (native — тут RANDOM() валиден)
    @Query(value = "SELECT q.id FROM questions q " +
            "JOIN categories c ON q.category_id = c.id " +
            "WHERE c.path LIKE CONCAT(:path, '%') " +
            "ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<Long> findRandomIdsByCategoryPath(@Param("path") String path, @Param("limit") int limit);

    // 2) Сущности с переводами по списку ID (JPQL, без RANDOM)
    @Query("SELECT DISTINCT q FROM QuestionEntity q " +
            "LEFT JOIN FETCH q.translations " +
            "WHERE q.id IN :ids")
    List<QuestionEntity> findByIdsWithTranslations(@Param("ids") List<Long> ids);

    // Остальные методы оставь как есть, если они где-то используются
    @Query("SELECT q FROM QuestionEntity q WHERE q.category.path LIKE CONCAT(:path, '%')")
    List<QuestionEntity> findByCategoryPathStartingWith(@Param("path") String path);

    @Query(value = "SELECT q.* FROM questions q JOIN categories c ON q.category_id = c.id WHERE c.path LIKE CONCAT(:path, '%') ORDER BY RANDOM() LIMIT :limit", nativeQuery = true)
    List<QuestionEntity> findRandomByCategoryPath(@Param("path") String path, @Param("limit") int limit);

    @Query("SELECT DISTINCT q FROM QuestionEntity q LEFT JOIN FETCH q.translations WHERE q.category.path LIKE CONCAT(:path, '%')")
    List<QuestionEntity> findByCategoryPathWithTranslations(@Param("path") String path);
}
