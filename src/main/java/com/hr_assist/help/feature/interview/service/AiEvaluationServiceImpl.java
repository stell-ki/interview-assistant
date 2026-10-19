package com.hr_assist.help.feature.interview.service;

import com.hr_assist.help.feature.interview.dto.AiEvaluationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiEvaluationServiceImpl implements AiEvaluationService {

    private final ChatClient chatClient;

    @Override
    public AiEvaluationDto evaluate(String questionText, String expectedAnswer, String candidateAnswer) {
        String prompt = """
            You are a technical interviewer evaluating a candidate's answer.

            Question: %s
            Expected answer: %s
            Candidate's answer: %s

            Return a JSON object with exactly two fields:
            - "score": integer from 0 to 10 (10 = perfect, 0 = no answer or completely wrong)
            - "feedback": short constructive comment in the same language as the candidate's answer.

            Scoring rules:
            - Empty or irrelevant answer → 0
            - Partially correct answer → 3–7
            - Fully correct answer → 8–10
            """.formatted(questionText, expectedAnswer, candidateAnswer);

        try {
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .entity(AiEvaluationDto.class);
        } catch (Exception e) {
            log.error("AI evaluation failed for question: {}", questionText, e);
            return new AiEvaluationDto(0, "AI evaluation failed: " + e.getMessage());
        }
    }
}
