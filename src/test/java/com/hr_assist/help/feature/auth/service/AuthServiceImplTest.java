package com.hr_assist.help.feature.auth.service;

import com.hr_assist.help.common.security.JwtTokenProvider;
import com.hr_assist.help.feature.auth.dto.LoginRequestDto;
import com.hr_assist.help.feature.auth.dto.LoginResponseDto;
import com.hr_assist.help.feature.auth.dto.RegisterRequestDto;
import com.hr_assist.help.feature.user.entity.UserEntity;
import com.hr_assist.help.feature.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void register_shouldSaveUserAndReturnToken() {
        RegisterRequestDto request = new RegisterRequestDto();
        request.setEmail("new@example.com");
        request.setPassword("pass");
        request.setFullName("New User");
        request.setRole("CANDIDATE");

        when(userRepository.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass")).thenReturn("encoded");
        when(jwtTokenProvider.createToken("new@example.com", "CANDIDATE")).thenReturn("token");

        UserEntity savedUser = new UserEntity();
        savedUser.setEmail("new@example.com");
        savedUser.setFullName("New User");
        savedUser.setRole(UserEntity.Role.CANDIDATE);
        when(userRepository.save(any(UserEntity.class))).thenReturn(savedUser);

        LoginResponseDto response = authService.register(request);

        assertEquals("token", response.getToken());
        assertEquals("new@example.com", response.getEmail());
        assertEquals("New User", response.getFullName());
        verify(userRepository).save(any(UserEntity.class));
    }

    @Test
    void register_shouldThrowIfEmailExists() {
        RegisterRequestDto request = new RegisterRequestDto();
        request.setEmail("existing@example.com");

        when(userRepository.findByEmail("existing@example.com")).thenReturn(Optional.of(new UserEntity()));

        assertThrows(RuntimeException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_shouldReturnTokenForValidCredentials() {
        LoginRequestDto request = new LoginRequestDto();
        request.setEmail("user@example.com");
        request.setPassword("pass");

        UserEntity user = new UserEntity();
        user.setEmail("user@example.com");
        user.setPassword("encoded");
        user.setFullName("User");
        user.setRole(UserEntity.Role.CANDIDATE);

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("pass", "encoded")).thenReturn(true);
        when(jwtTokenProvider.createToken("user@example.com", "CANDIDATE")).thenReturn("token");

        LoginResponseDto response = authService.login(request);

        assertEquals("token", response.getToken());
        assertEquals("user@example.com", response.getEmail());
        assertEquals("User", response.getFullName());
    }

    @Test
    void login_shouldThrowForInvalidCredentials() {
        LoginRequestDto request = new LoginRequestDto();
        request.setEmail("wrong@example.com");
        request.setPassword("wrong");

        when(userRepository.findByEmail("wrong@example.com")).thenThrow(new RuntimeException("Invalid credentials"));

        assertThrows(RuntimeException.class, () -> authService.login(request));
    }
}
