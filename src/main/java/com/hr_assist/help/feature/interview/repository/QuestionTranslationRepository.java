package com.hr_assist.help.feature.interview.repository;

import com.hr_assist.help.feature.interview.entity.QuestionTranslationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionTranslationRepository extends JpaRepository<QuestionTranslationEntity, Long> {
}
