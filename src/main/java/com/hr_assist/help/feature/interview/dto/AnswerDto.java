package com.hr_assist.help.feature.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AnswerDto {
    private Long answerId;
    private Long questionId;
    private String candidateAnswer;
    private Integer score;
    private String feedback;
}
