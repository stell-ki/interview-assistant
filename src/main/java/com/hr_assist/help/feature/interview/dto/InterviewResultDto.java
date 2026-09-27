package com.hr_assist.help.feature.interview.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewResultDto {
    private Long interviewId;
    private Long candidateId;
    private Integer totalScore;
    private String status;
}
