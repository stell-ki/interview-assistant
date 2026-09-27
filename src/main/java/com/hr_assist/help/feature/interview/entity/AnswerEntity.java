package com.hr_assist.help.feature.interview.entity;

import com.hr_assist.help.feature.user.entity.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "answers", uniqueConstraints = @UniqueConstraint(columnNames = {"interview_id", "question_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"interview", "question", "hr"})   // исключаем ленивые связи
public class AnswerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "interview_id", nullable = false)
    private InterviewEntity interview;

    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private QuestionEntity question;

    @Column(name = "candidate_answer", length = 15000)
    private String candidateAnswer;

    // ===== Оценка AI =====
    @Column(name = "ai_score")
    private Integer aiScore;              // 0–10

    @Column(name = "ai_feedback", length = 2000)
    private String aiFeedback;

    @Column(name = "ai_evaluated_at")
    private LocalDateTime aiEvaluatedAt;

    // ===== Оценка HR =====
    @Column(name = "hr_score")
    private Integer hrScore;              // 0–10

    @Column(name = "hr_feedback", length = 2000)
    private String hrFeedback;

    @ManyToOne
    @JoinColumn(name = "hr_id")
    private UserEntity hr;                // кто именно из HR оценил

    @Column(name = "hr_evaluated_at")
    private LocalDateTime hrEvaluatedAt;

    // ===== Итог =====
    @Column(name = "final_score")
    private Integer finalScore;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AnswerEntity other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();   // константа для одного класса
    }

}
