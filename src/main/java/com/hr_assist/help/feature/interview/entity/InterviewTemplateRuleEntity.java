package com.hr_assist.help.feature.interview.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "interview_template_rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = { "template", "category"})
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InterviewTemplateRuleEntity other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
