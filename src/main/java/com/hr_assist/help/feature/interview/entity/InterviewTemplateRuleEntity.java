package com.hr_assist.help.feature.interview.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "interview_template_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterviewTemplateRuleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "template_id", nullable = false)
    private InterviewTemplateEntity template;

    @ManyToOne
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryEntity category;

    private Integer questionCount;    // сколько вопросов из этой категории
    private Integer difficultyMin;    // минимальная сложность (опционально)
    private Integer difficultyMax;    // максимальная сложность
}
