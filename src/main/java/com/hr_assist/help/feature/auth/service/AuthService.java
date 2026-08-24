package com.hr_assist.help.feature.auth.service;

import com.hr_assist.help.feature.auth.dto.LoginRequestDto;
import com.hr_assist.help.feature.auth.dto.LoginResponseDto;
import com.hr_assist.help.feature.auth.dto.RegisterRequestDto;

public interface AuthService {
    LoginResponseDto register(RegisterRequestDto request);
    LoginResponseDto login(LoginRequestDto request);
}