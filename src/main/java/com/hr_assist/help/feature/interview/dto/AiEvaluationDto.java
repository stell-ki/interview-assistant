package com.hr_assist.help.feature.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiEvaluationDto {
    private Integer score;      // 0–10
    private String feedback;    // краткий комментарий
}
