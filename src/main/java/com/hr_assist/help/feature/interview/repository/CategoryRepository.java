package com.hr_assist.help.feature.interview.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.hr_assist.help.feature.interview.entity.CategoryEntity;

public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {
	 Optional<CategoryEntity> findByPath(String path);

	 Optional<CategoryEntity> findByName(String name);
}