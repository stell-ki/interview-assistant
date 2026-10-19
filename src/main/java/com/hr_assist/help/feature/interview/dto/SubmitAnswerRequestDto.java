package com.hr_assist.help.feature.interview.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubmitAnswerRequestDto {

    @NotNull
    private Long interviewId;

    @NotNull
    private Long questionId;

    @NotBlank
    private String candidateAnswer;

    // опционально: язык вопроса
    private String language = "en";
}
