package com.hr_assist.help.integration;

import tools.jackson.databind.json.JsonMapper;
import com.hr_assist.help.feature.auth.dto.LoginResponseDto;
import com.hr_assist.help.feature.auth.dto.RegisterRequestDto;
import com.hr_assist.help.feature.interview.dto.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class InterviewIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private JsonMapper jsonMapper;

    @Test
    void fullInterviewFlow() throws Exception {
        // 1. Регистрируем кандидата с уникальным email
        String email = "cand_" + System.currentTimeMillis() + "@test.com";
        RegisterRequestDto reg = new RegisterRequestDto();
        reg.setEmail(email);
        reg.setPassword("pass123");
        reg.setFullName("Candidate");
        reg.setRole("CANDIDATE");

        MvcResult regResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(reg)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponseDto login = jsonMapper.readValue(
                regResult.getResponse().getContentAsString(),
                LoginResponseDto.class);
        String token = login.getToken();

        // candidateId берём из БД через репозиторий, либо возвращаем его в DTO регистрации

        // 2. Стартуем интервью
        StartInterviewRequestDto start = new StartInterviewRequestDto();
        start.setCandidateId(1L);   // ← подставьте реальный id
        start.setCategoryPath("/Java/Core");
        start.setQuestionCount(2);
        start.setLanguage("ru");

        MvcResult startResult = mockMvc.perform(post("/api/interview/start")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(start)))
                .andExpect(status().isOk())
                .andReturn();

        InterviewSessionDto session = jsonMapper.readValue(
                startResult.getResponse().getContentAsString(),
                InterviewSessionDto.class);

        assertThat(session.getQuestions()).hasSize(2);
        Long interviewId = session.getInterviewId();
        Long questionId = session.getQuestions().get(0).getId();

        // 3. Отвечаем на вопрос
        mockMvc.perform(post("/api/interview/answer")
                        .header("Authorization", "Bearer " + token)
                        .param("interviewId", interviewId.toString())
                        .param("questionId", questionId.toString())
                        .param("candidateAnswer", "My answer"))
                .andExpect(status().isOk());

        // 4. Завершаем интервью
        MvcResult finishResult = mockMvc.perform(post("/api/interview/finish")
                        .header("Authorization", "Bearer " + token)
                        .param("interviewId", interviewId.toString()))
                .andExpect(status().isOk())
                .andReturn();

        InterviewResultDto result = jsonMapper.readValue(
                finishResult.getResponse().getContentAsString(),
                InterviewResultDto.class);

        assertThat(result.getStatus()).isEqualTo("COMPLETED");
        assertThat(result.getTotalScore()).isNotNull();
    }
}
