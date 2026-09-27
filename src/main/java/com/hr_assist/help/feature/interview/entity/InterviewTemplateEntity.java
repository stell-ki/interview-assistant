package com.hr_assist.help.feature.interview.entity;

import com.hr_assist.help.feature.user.entity.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "interview_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"createdBy", "rules"})
public class InterviewTemplateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;              // "Java Junior Developer"
    private String description;
    private Integer totalQuestions;   // общее количество (можно посчитать из правил)

    @ManyToOne
    @JoinColumn(name = "created_by")
    private UserEntity createdBy;      // HR или ADMIN

    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "template", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<InterviewTemplateRuleEntity> rules = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InterviewTemplateEntity other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
