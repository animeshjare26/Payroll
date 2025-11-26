package com.animesh.JobPortal.service;

import com.animesh.JobPortal.dto.CreateUserDto;
import com.animesh.JobPortal.dto.LoginRequestDto;
import com.animesh.JobPortal.dto.LoginResponseDto;
import com.animesh.JobPortal.dto.VerifyOTP;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

public interface AuthService {

    LoginResponseDto signUp( CreateUserDto createUserDto);

    LoginResponseDto login(@Valid LoginRequestDto loginRequestDto);

    Map<String, String> refreshAccessToken(@NotNull(message = "Refresh token cannot be null") @NotBlank(message = "Refresh token cannot be blank") @NotEmpty(message = "Refresh token cannot be empty") String token);

    void generateOtp(@NotNull(message = "Email is required") String email);

    void verifyOtp(@Valid VerifyOTP verifyOTP);

    void logout(HttpServletRequest request);
}
