package com.hr_assist.help.feature.interview.dto;


import lombok.Data;

@Data
public class StartInterviewRequestDto {
    private Long candidateId;
    private String categoryPath; 
    private int questionCount = 5;
    private String language = "en";
}
