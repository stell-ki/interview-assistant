package com.hr_assist.help.feature.interview.repository;

import com.hr_assist.help.feature.interview.entity.InterviewTemplateRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewTemplateRuleRepository extends JpaRepository<InterviewTemplateRuleEntity, Long> {
    List<InterviewTemplateRuleEntity> findByTemplateId(Long templateId);
}
