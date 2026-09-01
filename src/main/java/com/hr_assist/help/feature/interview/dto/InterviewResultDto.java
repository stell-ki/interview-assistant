package com.hr_assist.help.feature.interview.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InterviewResultDto {
    private Long interviewId;
    private Long candidateId;
    private Integer totalScore;
    private String status;
}
