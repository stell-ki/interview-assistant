package com.hr_assist.help.feature.interview.service;

import com.hr_assist.help.feature.interview.dto.AiEvaluationDto;

public interface AiEvaluationService {
    AiEvaluationDto evaluate(String questionText, String expectedAnswer, String candidateAnswer);
}
