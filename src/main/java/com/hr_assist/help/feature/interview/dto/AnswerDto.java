package com.hr_assist.help.feature.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class AnswerDto {
    private Long answerId;
    private Long questionId;
    private String candidateAnswer;

    // Оценка AI
    private Integer aiScore;
    private String aiFeedback;
    private LocalDateTime aiEvaluatedAt;

    // Оценка HR
    private Integer hrScore;
    private String hrFeedback;
    private LocalDateTime hrEvaluatedAt;

    // Итог
    private Integer finalScore;
}