package com.hr_assist.help.feature.interview.dto;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class InterviewSessionDto {
    private Long interviewId;
    private String category;
    private List<QuestionDto> questions;
}
