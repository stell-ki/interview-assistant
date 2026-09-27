package com.hr_assist.help.feature.interview.controller;

import tools.jackson.databind.json.JsonMapper;
import com.hr_assist.help.common.security.JwtAuthenticationFilter;
import com.hr_assist.help.feature.interview.dto.*;
import com.hr_assist.help.feature.interview.service.InterviewService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;


import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InterviewController.class)
@AutoConfigureMockMvc(addFilters = false)
class InterviewControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private InterviewService interviewService;
    @MockitoBean private JwtAuthenticationFilter jwtAuthenticationFilter;
    @Autowired private JsonMapper jsonMapper;

    @Test
    void startInterview_returnsSession() throws Exception {
        StartInterviewRequestDto req = new StartInterviewRequestDto();
        req.setCandidateId(1L);
        req.setCategoryPath("/Java/Core");
        req.setQuestionCount(2);
        req.setLanguage("en");

        InterviewSessionDto session = InterviewSessionDto.builder()
                .interviewId(50L)
                .category("Core")
                .questions(List.of(new QuestionDto(100L, "What is ArrayList?", null)))
                .build();

        when(interviewService.startInterview(1L, "/Java/Core", 2, "en")).thenReturn(session);

        mockMvc.perform(post("/api/interview/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.interviewId").value(50L))
                .andExpect(jsonPath("$.questions[0].text").value("What is ArrayList?"));
    }

    @Test
    void submitAnswer_returnsAnswer() throws Exception {
        AnswerDto answer = new AnswerDto(500L, 100L, "my answer",
                null, null, null, null, null, null, null);
        when(interviewService.submitAnswer(50L, 100L, "my answer")).thenReturn(answer);

        mockMvc.perform(post("/api/interview/answer")
                        .param("interviewId", "50")
                        .param("questionId", "100")
                        .param("candidateAnswer", "my answer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answerId").value(500L));
    }

    @Test
    void finishInterview_returnsResult() throws Exception {
        InterviewResultDto result = InterviewResultDto.builder()
                .interviewId(50L)
                .candidateId(1L)
                .totalScore(70)
                .status("COMPLETED")
                .build();

        when(interviewService.finishInterview(50L)).thenReturn(result);

        mockMvc.perform(post("/api/interview/finish")
                        .param("interviewId", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalScore").value(70));
    }
}
