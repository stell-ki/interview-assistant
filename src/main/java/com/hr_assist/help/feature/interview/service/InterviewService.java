package com.hr_assist.help.feature.interview.service;

import com.hr_assist.help.feature.interview.dto.*;

import java.util.List;

public interface InterviewService {
    InterviewSessionDto startInterview(Long candidateId, String categoryPath, int questionCount, String language);
    AnswerDto submitAnswer(Long interviewId, Long questionId, String candidateAnswer);
    InterviewResultDto finishInterview(Long interviewId);
    List<AnswerDto> getAnswersByCandidate(Long candidateId);
}
