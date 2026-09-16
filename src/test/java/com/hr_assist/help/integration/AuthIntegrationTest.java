package com.hr_assist.help.integration;

import tools.jackson.databind.json.JsonMapper;
import com.hr_assist.help.feature.auth.dto.LoginRequestDto;
import com.hr_assist.help.feature.auth.dto.LoginResponseDto;
import com.hr_assist.help.feature.auth.dto.RegisterRequestDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc              // включает реальные фильтры (в т.ч. безопасность)
//@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Test
    void shouldRegisterAndLogin() throws Exception {
        // 1. Регистрация
        RegisterRequestDto registerRequest = new RegisterRequestDto();
        String email = "testuser_" + System.currentTimeMillis() + "@example.com";
        registerRequest.setEmail(email);
        registerRequest.setPassword("password123");
        registerRequest.setFullName("Test User");
        registerRequest.setRole("CANDIDATE");

        MvcResult registerResult = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponseDto registerResponse = jsonMapper.readValue(
                registerResult.getResponse().getContentAsString(),
                LoginResponseDto.class);

        assertThat(registerResponse.getToken()).isNotBlank();

        // 2. Логин
        LoginRequestDto loginRequest = new LoginRequestDto();
        loginRequest.setEmail("testuser@example.com");
        loginRequest.setPassword("password123");

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();

        LoginResponseDto loginResponse = jsonMapper.readValue(
                loginResult.getResponse().getContentAsString(),
                LoginResponseDto.class);

        assertThat(loginResponse.getToken()).isNotBlank();
        assertThat(loginResponse.getEmail()).isEqualTo("testuser@example.com");
    }
}