package com.hr_assist.help.feature.interview.controller;

import com.hr_assist.help.feature.interview.dto.*;
import com.hr_assist.help.feature.interview.service.InterviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interview")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping("/start")
    public ResponseEntity<InterviewSessionDto> startInterview(@RequestBody StartInterviewRequestDto request) {
        return ResponseEntity.ok(interviewService.startInterview(
                request.getCandidateId(),
                request.getCategoryPath(),
                request.getQuestionCount(),
                request.getLanguage()
        ));
    }

    @PostMapping("/answer")
    public ResponseEntity<AnswerDto> submitAnswer(@Valid @RequestBody SubmitAnswerRequestDto request) {
        return ResponseEntity.ok(interviewService.submitAnswer(
                request.getInterviewId(),
                request.getQuestionId(),
                request.getCandidateAnswer()
        ));
    }

    @PostMapping("/finish")
    public ResponseEntity<InterviewResultDto> finishInterview(@RequestParam Long interviewId) {
        return ResponseEntity.ok(interviewService.finishInterview(interviewId));
    }

    @GetMapping("/candidate/{candidateId}/answers")
    public ResponseEntity<List<AnswerDto>> getAnswers(@PathVariable Long candidateId) {
        return ResponseEntity.ok(interviewService.getAnswersByCandidate(candidateId));
    }
}
