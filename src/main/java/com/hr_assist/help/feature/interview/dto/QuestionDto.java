package com.hr_assist.help.feature.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class QuestionDto {
    private Long id;
    private String text;
    private String expectedAnswer;
}